package tn.esprit.shopconnect.paiement.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.shopconnect.paiement.client.CommandeClient;
import tn.esprit.shopconnect.paiement.dto.CommandeCreeeEvent;
import tn.esprit.shopconnect.paiement.dto.CommandeDto;
import tn.esprit.shopconnect.paiement.dto.ConfirmationRequest;
import tn.esprit.shopconnect.paiement.dto.FactureResponse;
import tn.esprit.shopconnect.paiement.dto.PaiementResponse;
import tn.esprit.shopconnect.paiement.entity.Facture;
import tn.esprit.shopconnect.paiement.entity.ModePaiement;
import tn.esprit.shopconnect.paiement.entity.Paiement;
import tn.esprit.shopconnect.paiement.entity.StatutPaiement;
import tn.esprit.shopconnect.paiement.exception.AccesInterditException;
import tn.esprit.shopconnect.paiement.exception.ConflitException;
import tn.esprit.shopconnect.paiement.exception.RessourceIntrouvableException;
import tn.esprit.shopconnect.paiement.mapper.PaiementMapper;
import tn.esprit.shopconnect.paiement.messaging.RabbitConfig;
import tn.esprit.shopconnect.paiement.repository.PaiementRepository;

/**
 * Paiement simulé.
 * 1. "commande.creee" reçu → paiement EN_ATTENTE (asynchrone).
 * 2. Le client confirme → on relit la commande (synchrone), on simule la banque.
 * 3. Validé → facture + "paiement.valide" ; refusé → "paiement.refuse".
 */
@Service
public class PaiementService {

    private static final Logger log = LoggerFactory.getLogger(PaiementService.class);

    /** TVA tunisienne standard : 19 %. Le montant de la commande est TTC. */
    private static final BigDecimal TAUX_TVA = new BigDecimal("0.19");

    private final PaiementRepository paiementRepository;
    private final CommandeClient commandeClient;
    private final RabbitTemplate rabbitTemplate;

    public PaiementService(PaiementRepository paiementRepository, CommandeClient commandeClient,
                           RabbitTemplate rabbitTemplate) {
        this.paiementRepository = paiementRepository;
        this.commandeClient = commandeClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    // ------------------------------------------------------ événement entrant

    @Transactional
    public void creerEnAttente(CommandeCreeeEvent event) {
        if (paiementRepository.existsByCommandeId(event.commandeId())) {
            return; // message reçu deux fois : on ne crée pas de doublon
        }
        Paiement paiement = new Paiement();
        paiement.setCommandeId(event.commandeId());
        paiement.setClientId(event.clientId());
        paiement.setMontant(event.montantTotal());
        paiement.setReference("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        paiementRepository.save(paiement);
        log.info("Paiement {} créé en attente pour la commande {}", paiement.getReference(), event.commandeId());
    }

    // ------------------------------------------------------------------ lecture

    @Transactional(readOnly = true)
    public PaiementResponse trouver(Long id, String clientId, boolean estAdmin) {
        Paiement paiement = chercher(id);
        verifierProprietaire(paiement, clientId, estAdmin);
        return PaiementMapper.versResponse(paiement);
    }

    @Transactional(readOnly = true)
    public List<PaiementResponse> lister(Long commandeId, String clientId, boolean estAdmin) {
        List<Paiement> paiements = commandeId != null
                ? paiementRepository.findByCommandeId(commandeId).stream().toList()
                : (estAdmin ? paiementRepository.findAll() : paiementRepository.findByClientIdOrderByIdDesc(clientId));
        return paiements.stream()
                .filter(p -> estAdmin || p.getClientId().equals(clientId))
                .map(PaiementMapper::versResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FactureResponse facture(Long paiementId, String clientId, boolean estAdmin) {
        Paiement paiement = chercher(paiementId);
        verifierProprietaire(paiement, clientId, estAdmin);
        if (paiement.getFacture() == null) {
            throw new RessourceIntrouvableException("Pas de facture : le paiement n'est pas validé");
        }
        return PaiementMapper.versResponse(paiement.getFacture());
    }

    // ------------------------------------------------------------ confirmation

    @Transactional
    public PaiementResponse confirmer(Long id, ConfirmationRequest request, String clientId, boolean estAdmin) {
        Paiement paiement = chercher(id);
        verifierProprietaire(paiement, clientId, estAdmin);
        if (paiement.getStatut() != StatutPaiement.EN_ATTENTE) {
            throw new ConflitException("Ce paiement est déjà " + paiement.getStatut());
        }
        if (request.mode() == ModePaiement.CARTE
                && (request.numeroCarte() == null || request.numeroCarte().replace(" ", "").length() != 16)) {
            throw new ConflitException("Numéro de carte invalide : 16 chiffres attendus");
        }

        // Synchrone : la commande doit toujours attendre son paiement (pas annulée entre-temps)
        CommandeDto commande = commandeClient.getCommande(paiement.getCommandeId());
        if (!CommandeDto.EN_ATTENTE_PAIEMENT.equals(commande.statut())) {
            throw new ConflitException("La commande n'attend plus de paiement (statut " + commande.statut() + ")");
        }

        paiement.setMode(request.mode());
        paiement.setDatePaiement(LocalDateTime.now());

        if (banqueAccepte(request)) {
            paiement.setStatut(StatutPaiement.VALIDE);
            paiement.setFacture(creerFacture(paiement));
            publier(RabbitConfig.PAIEMENT_VALIDE, paiement, commande);
        } else {
            paiement.setStatut(StatutPaiement.REFUSE);
            publier(RabbitConfig.PAIEMENT_REFUSE, paiement, commande);
        }
        return PaiementMapper.versResponse(paiement);
    }

    /** Le client abandonne le paiement : la commande sera annulée et le stock rendu. */
    @Transactional
    public PaiementResponse annuler(Long id, String clientId, boolean estAdmin) {
        Paiement paiement = chercher(id);
        verifierProprietaire(paiement, clientId, estAdmin);
        if (paiement.getStatut() != StatutPaiement.EN_ATTENTE) {
            throw new ConflitException("Seul un paiement en attente peut être annulé");
        }
        CommandeDto commande = commandeClient.getCommande(paiement.getCommandeId());
        paiement.setStatut(StatutPaiement.REFUSE);
        paiement.setDatePaiement(LocalDateTime.now());
        publier(RabbitConfig.PAIEMENT_REFUSE, paiement, commande);
        return PaiementMapper.versResponse(paiement);
    }

    // ----------------------------------------------------------------- privées

    /** Simulation : la carte de test se terminant par 0002 est refusée. */
    private boolean banqueAccepte(ConfirmationRequest request) {
        return request.mode() != ModePaiement.CARTE || !request.numeroCarte().replace(" ", "").endsWith("0002");
    }

    private Facture creerFacture(Paiement paiement) {
        BigDecimal ttc = paiement.getMontant();
        BigDecimal ht = ttc.divide(BigDecimal.ONE.add(TAUX_TVA), 3, RoundingMode.HALF_UP);
        Facture facture = new Facture();
        facture.setNumero(String.format("FAC-%d-%06d", LocalDateTime.now().getYear(), paiement.getId()));
        facture.setMontantTTC(ttc);
        facture.setMontantHT(ht);
        facture.setTva(ttc.subtract(ht));
        return facture;
    }

    private void publier(String cle, Paiement paiement, CommandeDto commande) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, cle, PaiementMapper.versEvenement(paiement, commande));
        log.info("{} publié pour la commande {}", cle, paiement.getCommandeId());
    }

    private Paiement chercher(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Paiement " + id + " introuvable"));
    }

    private void verifierProprietaire(Paiement paiement, String clientId, boolean estAdmin) {
        if (!estAdmin && !paiement.getClientId().equals(clientId)) {
            throw new AccesInterditException("Ce paiement ne vous appartient pas");
        }
    }
}
