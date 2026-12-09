package tn.esprit.shopconnect.panier.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.shopconnect.panier.client.ProduitClient;
import tn.esprit.shopconnect.panier.dto.AjoutLigneRequest;
import tn.esprit.shopconnect.panier.dto.PanierResponse;
import tn.esprit.shopconnect.panier.dto.ProduitDto;
import tn.esprit.shopconnect.panier.dto.TotalResponse;
import tn.esprit.shopconnect.panier.entity.LignePanier;
import tn.esprit.shopconnect.panier.entity.Panier;
import tn.esprit.shopconnect.panier.exception.ConflitException;
import tn.esprit.shopconnect.panier.exception.RessourceIntrouvableException;
import tn.esprit.shopconnect.panier.mapper.PanierMapper;
import tn.esprit.shopconnect.panier.repository.PanierRepository;

/**
 * Logique métier du panier.
 * Le stock n'est PAS réservé ici : il ne l'est qu'à la commande (commande-service).
 * Le panier vérifie seulement que le produit est en vente et qu'il y a assez de stock.
 */
@Service
public class PanierService {

    private final PanierRepository panierRepository;
    private final ProduitClient produitClient;

    public PanierService(PanierRepository panierRepository, ProduitClient produitClient) {
        this.panierRepository = panierRepository;
        this.produitClient = produitClient;
    }

    @Transactional(readOnly = true)
    public PanierResponse consulter(String clientId) {
        Panier panier = panierRepository.findByClientId(clientId).orElseGet(() -> new Panier(clientId));
        return PanierMapper.versResponse(panier);
    }

    @Transactional(readOnly = true)
    public TotalResponse total(String clientId) {
        Panier panier = panierRepository.findByClientId(clientId).orElseGet(() -> new Panier(clientId));
        int articles = panier.getLignes().stream().mapToInt(LignePanier::getQuantite).sum();
        return new TotalResponse(clientId, articles, panier.getTotal());
    }

    @Transactional
    public PanierResponse ajouter(String clientId, AjoutLigneRequest request) {
        // Appel synchrone : prix, statut et stock du produit
        ProduitDto produit = produitClient.getProduit(request.produitId());
        if (!ProduitDto.EN_VENTE.equals(produit.statut())) {
            throw new ConflitException("Le produit '" + produit.nom() + "' n'est pas disponible à la vente");
        }

        Panier panier = panierRepository.findByClientId(clientId)
                .orElseGet(() -> panierRepository.save(new Panier(clientId)));

        if (panier.getBoutiqueId() != null && !panier.getBoutiqueId().equals(produit.boutiqueId())) {
            throw new ConflitException("Votre panier contient déjà des produits d'une autre boutique : "
                    + "passez commande ou videz-le d'abord");
        }

        LignePanier ligne = panier.ligneDuProduit(produit.id()).orElse(null);
        int nouvelleQuantite = request.quantite() + (ligne != null ? ligne.getQuantite() : 0);
        verifierStock(produit, nouvelleQuantite);

        if (ligne == null) {
            panier.ajouterLigne(new LignePanier(produit.id(), nouvelleQuantite, produit.prix()));
        } else {
            ligne.setQuantite(nouvelleQuantite);
            ligne.setPrixUnitaire(produit.prix());
        }
        panier.setBoutiqueId(produit.boutiqueId());
        panier.recalculer();
        return PanierMapper.versResponse(panier);
    }

    @Transactional
    public PanierResponse modifierQuantite(String clientId, Long produitId, int quantite) {
        Panier panier = chercher(clientId);
        LignePanier ligne = panier.ligneDuProduit(produitId)
                .orElseThrow(() -> new RessourceIntrouvableException("Le produit " + produitId + " n'est pas dans le panier"));

        ProduitDto produit = produitClient.getProduit(produitId);
        verifierStock(produit, quantite);

        ligne.setQuantite(quantite);
        ligne.setPrixUnitaire(produit.prix());
        panier.recalculer();
        return PanierMapper.versResponse(panier);
    }

    @Transactional
    public void retirer(String clientId, Long produitId) {
        Panier panier = chercher(clientId);
        LignePanier ligne = panier.ligneDuProduit(produitId)
                .orElseThrow(() -> new RessourceIntrouvableException("Le produit " + produitId + " n'est pas dans le panier"));
        panier.retirerLigne(ligne);
        panier.recalculer();
    }

    /** Appelé par le client, ou par l'événement commande.creee. */
    @Transactional
    public void vider(String clientId) {
        panierRepository.findByClientId(clientId).ifPresent(panier -> {
            panier.vider();
            panier.recalculer();
        });
    }

    private Panier chercher(String clientId) {
        return panierRepository.findByClientId(clientId)
                .orElseThrow(() -> new RessourceIntrouvableException("Panier vide"));
    }

    private void verifierStock(ProduitDto produit, int quantite) {
        if (produit.quantiteStock() < quantite) {
            throw new ConflitException("Stock insuffisant pour '" + produit.nom() + "' : "
                    + produit.quantiteStock() + " disponible(s)");
        }
    }
}
