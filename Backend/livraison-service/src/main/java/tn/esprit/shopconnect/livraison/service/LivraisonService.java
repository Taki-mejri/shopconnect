package tn.esprit.shopconnect.livraison.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.shopconnect.livraison.client.BoutiqueClient;
import tn.esprit.shopconnect.livraison.dto.BoutiqueDto;
import tn.esprit.shopconnect.livraison.dto.LivraisonResponse;
import tn.esprit.shopconnect.livraison.dto.PaiementEvent;
import tn.esprit.shopconnect.livraison.dto.StatutRequest;
import tn.esprit.shopconnect.livraison.dto.SuiviRequest;
import tn.esprit.shopconnect.livraison.dto.SuiviResponse;
import tn.esprit.shopconnect.livraison.entity.Livraison;
import tn.esprit.shopconnect.livraison.entity.StatutLivraison;
import tn.esprit.shopconnect.livraison.entity.SuiviColis;
import tn.esprit.shopconnect.livraison.exception.AccesInterditException;
import tn.esprit.shopconnect.livraison.exception.ConflitException;
import tn.esprit.shopconnect.livraison.exception.RessourceIntrouvableException;
import tn.esprit.shopconnect.livraison.mapper.LivraisonMapper;
import tn.esprit.shopconnect.livraison.messaging.RabbitConfig;
import tn.esprit.shopconnect.livraison.repository.LivraisonRepository;

/**
 * Logique métier des livraisons.
 * - "paiement.valide" reçu → livraison A_PREPARER (asynchrone).
 * - Le vendeur fait avancer le statut ; à chaque étape un SuiviColis est ajouté
 *   et un événement est publié pour mettre la commande à jour.
 */
@Service
public class LivraisonService {

    private static final Logger log = LoggerFactory.getLogger(LivraisonService.class);

    private final LivraisonRepository livraisonRepository;
    private final BoutiqueClient boutiqueClient;
    private final RabbitTemplate rabbitTemplate;

    public LivraisonService(LivraisonRepository livraisonRepository, BoutiqueClient boutiqueClient,
                            RabbitTemplate rabbitTemplate) {
        this.livraisonRepository = livraisonRepository;
        this.boutiqueClient = boutiqueClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    // ------------------------------------------------------ événement entrant

    @Transactional
    public void creerDepuisPaiement(PaiementEvent event) {
        if (livraisonRepository.existsByCommandeId(event.commandeId())) {
            return; // message reçu deux fois : pas de doublon
        }
        Livraison livraison = new Livraison();
        livraison.setCommandeId(event.commandeId());
        livraison.setClientId(event.clientId());
        livraison.setBoutiqueId(event.boutiqueId());
        livraison.setAdresse(event.adresseLivraison());
        livraison.ajouterSuivi(new SuiviColis("Commande payée", "Colis en préparation par la boutique"));
        livraisonRepository.save(livraison);
        log.info("Livraison créée pour la commande {}", event.commandeId());
    }

    // ------------------------------------------------------------------ lecture

    @Transactional(readOnly = true)
    public LivraisonResponse trouver(Long id, Utilisateur utilisateur) {
        Livraison livraison = chercher(id);
        verifierLecture(livraison, utilisateur);
        return LivraisonMapper.versResponse(livraison);
    }

    @Transactional(readOnly = true)
    public List<LivraisonResponse> lister(Long commandeId, Long boutiqueId, Utilisateur utilisateur) {
        List<Livraison> livraisons;
        if (commandeId != null) {
            livraisons = livraisonRepository.findByCommandeId(commandeId).stream().toList();
        } else if (boutiqueId != null) {
            if (utilisateur.estVendeur() && !utilisateur.estAdmin()) {
                verifierVendeur(boutiqueId, utilisateur.id());
            }
            livraisons = livraisonRepository.findByBoutiqueIdOrderByIdDesc(boutiqueId);
        } else if (utilisateur.estAdmin()) {
            livraisons = livraisonRepository.findAllByOrderByIdDesc();
        } else {
            livraisons = livraisonRepository.findByClientIdOrderByIdDesc(utilisateur.id());
        }
        return livraisons.stream()
                .filter(l -> peutLire(l, utilisateur))
                .map(LivraisonMapper::versResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SuiviResponse> suivis(Long id, Utilisateur utilisateur) {
        Livraison livraison = chercher(id);
        verifierLecture(livraison, utilisateur);
        return livraison.getSuivis().stream().map(LivraisonMapper::versResponse).toList();
    }

    // ----------------------------------------------------------------- vendeur

    @Transactional
    public LivraisonResponse changerStatut(Long id, StatutRequest request, Utilisateur utilisateur) {
        Livraison livraison = chercher(id);
        if (!utilisateur.estAdmin()) {
            verifierVendeur(livraison.getBoutiqueId(), utilisateur.id());
        }

        StatutLivraison actuel = livraison.getStatut();
        StatutLivraison nouveau = request.statut();

        if (actuel == StatutLivraison.A_PREPARER && nouveau == StatutLivraison.EXPEDIEE) {
            if (estVide(request.transporteur()) || estVide(request.numeroSuivi())) {
                throw new ConflitException("Transporteur et numéro de suivi obligatoires pour expédier");
            }
            livraison.setTransporteur(request.transporteur());
            livraison.setNumeroSuivi(request.numeroSuivi());
            livraison.setDateExpedition(LocalDate.now());
            livraison.setStatut(StatutLivraison.EXPEDIEE);
            livraison.ajouterSuivi(new SuiviColis("Expédié", texte(request.commentaire(),
                    "Remis à " + request.transporteur() + " (suivi " + request.numeroSuivi() + ")")));
            publier(RabbitConfig.LIVRAISON_EXPEDIEE, livraison);
        } else if (actuel == StatutLivraison.EXPEDIEE && nouveau == StatutLivraison.LIVREE) {
            livraison.setStatut(StatutLivraison.LIVREE);
            livraison.ajouterSuivi(new SuiviColis("Livré", texte(request.commentaire(), "Colis remis au client")));
            publier(RabbitConfig.LIVRAISON_LIVREE, livraison);
        } else {
            throw new ConflitException("Passage de " + actuel + " à " + nouveau + " impossible");
        }
        // flush : le nouveau suivi reçoit son id avant d'être renvoyé
        livraisonRepository.saveAndFlush(livraison);
        return LivraisonMapper.versResponse(livraison);
    }

    @Transactional
    public SuiviResponse ajouterSuivi(Long id, SuiviRequest request, Utilisateur utilisateur) {
        Livraison livraison = chercher(id);
        if (!utilisateur.estAdmin()) {
            verifierVendeur(livraison.getBoutiqueId(), utilisateur.id());
        }
        if (livraison.getStatut() == StatutLivraison.LIVREE) {
            throw new ConflitException("La livraison est terminée");
        }
        SuiviColis suivi = new SuiviColis(request.etape(), request.commentaire());
        livraison.ajouterSuivi(suivi);
        livraisonRepository.saveAndFlush(livraison);
        return LivraisonMapper.versResponse(suivi);
    }

    // ----------------------------------------------------------------- privées

    private Livraison chercher(Long id) {
        return livraisonRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livraison " + id + " introuvable"));
    }

    /** Appel synchrone à boutique-service : le vendeur est-il propriétaire de la boutique ? */
    private void verifierVendeur(Long boutiqueId, String vendeurId) {
        BoutiqueDto boutique = boutiqueClient.getBoutique(boutiqueId);
        if (!vendeurId.equals(boutique.vendeurKeycloakId())) {
            throw new AccesInterditException("Cette livraison concerne une boutique qui ne vous appartient pas");
        }
    }

    private void verifierLecture(Livraison livraison, Utilisateur utilisateur) {
        if (utilisateur.estVendeur() && !utilisateur.estAdmin()) {
            verifierVendeur(livraison.getBoutiqueId(), utilisateur.id());
        } else if (!peutLire(livraison, utilisateur)) {
            throw new AccesInterditException("Cette livraison ne vous concerne pas");
        }
    }

    /** Client : seulement ses livraisons. Vendeur et admin : contrôlés ailleurs. */
    private boolean peutLire(Livraison livraison, Utilisateur utilisateur) {
        return utilisateur.estAdmin() || utilisateur.estVendeur() || livraison.getClientId().equals(utilisateur.id());
    }

    private void publier(String cle, Livraison livraison) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, cle, LivraisonMapper.versEvenement(livraison));
        log.info("{} publié pour la commande {}", cle, livraison.getCommandeId());
    }

    private static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }

    private static String texte(String valeur, String parDefaut) {
        return estVide(valeur) ? parDefaut : valeur;
    }

    /** Ce que le service doit savoir de l'utilisateur connecté. */
    public record Utilisateur(String id, boolean estVendeur, boolean estAdmin) {
    }
}
