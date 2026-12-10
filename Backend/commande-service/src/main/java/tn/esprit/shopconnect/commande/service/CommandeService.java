package tn.esprit.shopconnect.commande.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.shopconnect.commande.client.PanierClient;
import tn.esprit.shopconnect.commande.client.ProduitClient;
import tn.esprit.shopconnect.commande.dto.CommandeRequest;
import tn.esprit.shopconnect.commande.dto.CommandeResponse;
import tn.esprit.shopconnect.commande.dto.PanierDto;
import tn.esprit.shopconnect.commande.dto.ProduitDto;
import tn.esprit.shopconnect.commande.dto.ReservationRequest;
import tn.esprit.shopconnect.commande.entity.Commande;
import tn.esprit.shopconnect.commande.entity.LigneCommande;
import tn.esprit.shopconnect.commande.entity.StatutCommande;
import tn.esprit.shopconnect.commande.exception.AccesInterditException;
import tn.esprit.shopconnect.commande.exception.ConflitException;
import tn.esprit.shopconnect.commande.exception.RessourceIntrouvableException;
import tn.esprit.shopconnect.commande.mapper.CommandeMapper;
import tn.esprit.shopconnect.commande.messaging.RabbitConfig;
import tn.esprit.shopconnect.commande.repository.CommandeRepository;

/**
 * Cœur du parcours d'achat.
 * Passer commande = lire le panier (synchrone) → réserver le stock de chaque
 * produit (synchrone) → enregistrer → publier "commande.creee" (asynchrone).
 */
@Service
public class CommandeService {

    private static final Logger log = LoggerFactory.getLogger(CommandeService.class);

    private final CommandeRepository commandeRepository;
    private final PanierClient panierClient;
    private final ProduitClient produitClient;
    private final RabbitTemplate rabbitTemplate;

    public CommandeService(CommandeRepository commandeRepository, PanierClient panierClient,
                           ProduitClient produitClient, RabbitTemplate rabbitTemplate) {
        this.commandeRepository = commandeRepository;
        this.panierClient = panierClient;
        this.produitClient = produitClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    // ------------------------------------------------------------ passer commande

    @Transactional
    public CommandeResponse creer(String clientId, CommandeRequest request) {
        PanierDto panier = panierClient.getPanier(clientId);
        if (panier.lignes() == null || panier.lignes().isEmpty()) {
            throw new ConflitException("Votre panier est vide");
        }

        Commande commande = new Commande();
        commande.setClientId(clientId);
        commande.setBoutiqueId(panier.boutiqueId());
        commande.setAdresseLivraison(request.adresseLivraison());

        // Réservation produit par produit. Si un produit échoue (rupture),
        // on rend le stock déjà réservé : c'est la "compensation".
        List<LigneCommande> reservees = new ArrayList<>();
        try {
            for (PanierDto.LignePanierDto ligne : panier.lignes()) {
                ProduitDto produit = produitClient.reserver(ligne.produitId(), new ReservationRequest(ligne.quantite()));
                LigneCommande ligneCommande = new LigneCommande(produit.id(), ligne.quantite(), produit.prix());
                reservees.add(ligneCommande);
                commande.ajouterLigne(ligneCommande);
            }
        } catch (RuntimeException erreur) {
            compenser(reservees);
            throw erreur;
        }

        commandeRepository.save(commande);

        // Asynchrone : paiement-service crée le paiement, panier-service vide le panier
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.COMMANDE_CREEE,
                CommandeMapper.versEvenement(commande));
        log.info("Commande {} créée pour {} : {} DT", commande.getId(), clientId, commande.getMontantTotal());

        return CommandeMapper.versResponse(commande);
    }

    // ------------------------------------------------------------------ lecture

    @Transactional(readOnly = true)
    public CommandeResponse trouver(Long id, String utilisateurId, boolean estClientSeulement) {
        Commande commande = chercher(id);
        if (estClientSeulement && !commande.getClientId().equals(utilisateurId)) {
            throw new AccesInterditException("Cette commande ne vous appartient pas");
        }
        return CommandeMapper.versResponse(commande);
    }

    @Transactional(readOnly = true)
    public List<CommandeResponse> lister(String clientId, Long boutiqueId) {
        List<Commande> commandes;
        if (clientId != null) {
            commandes = commandeRepository.findByClientIdOrderByIdDesc(clientId);
        } else if (boutiqueId != null) {
            commandes = commandeRepository.findByBoutiqueIdOrderByIdDesc(boutiqueId);
        } else {
            commandes = commandeRepository.findAllByOrderByIdDesc();
        }
        return commandes.stream().map(CommandeMapper::versResponse).toList();
    }

    // --------------------------------------------------------------- annulation

    @Transactional
    public CommandeResponse annuler(Long id, String clientId, boolean estAdmin) {
        Commande commande = chercher(id);
        if (!estAdmin && !commande.getClientId().equals(clientId)) {
            throw new AccesInterditException("Cette commande ne vous appartient pas");
        }
        if (commande.getStatut() != StatutCommande.EN_ATTENTE_PAIEMENT) {
            throw new ConflitException("Seule une commande en attente de paiement peut être annulée");
        }
        compenser(commande.getLignes());
        commande.setStatut(StatutCommande.ANNULEE);
        return CommandeMapper.versResponse(commande);
    }

    // ------------------------------------------- mises à jour par les événements

    @Transactional
    public void changerStatut(Long commandeId, StatutCommande nouveau) {
        commandeRepository.findById(commandeId).ifPresentOrElse(commande -> {
            if (commande.getStatut() == StatutCommande.ANNULEE) {
                log.warn("Commande {} déjà annulée : passage à {} ignoré", commandeId, nouveau);
                return;
            }
            commande.setStatut(nouveau);
            log.info("Commande {} → {}", commandeId, nouveau);
        }, () -> log.warn("Événement pour une commande inconnue : {}", commandeId));
    }

    // ----------------------------------------------------------------- privées

    private Commande chercher(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande " + id + " introuvable"));
    }

    /** Rend le stock réservé ; une erreur ici est journalisée sans bloquer le reste. */
    private void compenser(List<LigneCommande> lignes) {
        for (LigneCommande ligne : lignes) {
            try {
                produitClient.liberer(ligne.getProduitId(), new ReservationRequest(ligne.getQuantite()));
            } catch (RuntimeException e) {
                log.error("Impossible de libérer le stock du produit {} : {}", ligne.getProduitId(), e.getMessage());
            }
        }
    }
}
