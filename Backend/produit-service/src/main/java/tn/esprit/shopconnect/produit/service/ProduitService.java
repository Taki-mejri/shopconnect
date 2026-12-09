package tn.esprit.shopconnect.produit.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.shopconnect.produit.client.BoutiqueClient;
import tn.esprit.shopconnect.produit.dto.BoutiqueDto;
import tn.esprit.shopconnect.produit.dto.LigneEvent;
import tn.esprit.shopconnect.produit.dto.ProduitRequest;
import tn.esprit.shopconnect.produit.dto.ProduitResponse;
import tn.esprit.shopconnect.produit.entity.Produit;
import tn.esprit.shopconnect.produit.entity.StatutProduit;
import tn.esprit.shopconnect.produit.exception.AccesInterditException;
import tn.esprit.shopconnect.produit.exception.ConflitException;
import tn.esprit.shopconnect.produit.exception.RessourceIntrouvableException;
import tn.esprit.shopconnect.produit.exception.ServiceIndisponibleException;
import tn.esprit.shopconnect.produit.mapper.ProduitMapper;
import tn.esprit.shopconnect.produit.repository.ProduitRepository;

/**
 * Logique métier du catalogue.
 * Le mapping entité → DTO se fait ici, à l'intérieur de la transaction,
 * car la catégorie est chargée à la demande (LAZY).
 */
@Service
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieService categorieService;
    private final BoutiqueClient boutiqueClient;

    public ProduitService(ProduitRepository produitRepository,
                          CategorieService categorieService,
                          BoutiqueClient boutiqueClient) {
        this.produitRepository = produitRepository;
        this.categorieService = categorieService;
        this.boutiqueClient = boutiqueClient;
    }

    // ------------------------------------------------------------------ lecture

    @Transactional(readOnly = true)
    public List<ProduitResponse> rechercher(Long categorieId, BigDecimal prixMax, Long boutiqueId, StatutProduit statut) {
        return produitRepository.rechercher(categorieId, prixMax, boutiqueId, statut).stream()
                .map(ProduitMapper::versResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProduitResponse trouver(Long id) {
        return ProduitMapper.versResponse(chercher(id));
    }

    // ------------------------------------------------------- gestion (vendeur)

    @Transactional
    public ProduitResponse creer(ProduitRequest request, String vendeurId, boolean estAdmin) {
        verifierBoutique(request.boutiqueId(), vendeurId, estAdmin);

        Produit produit = new Produit();
        remplir(produit, request);
        return ProduitMapper.versResponse(produitRepository.save(produit));
    }

    @Transactional
    public ProduitResponse modifier(Long id, ProduitRequest request, String vendeurId, boolean estAdmin) {
        Produit produit = chercher(id);
        verifierBoutique(produit.getBoutiqueId(), vendeurId, estAdmin);
        if (!produit.getBoutiqueId().equals(request.boutiqueId())) {
            throw new ConflitException("Un produit ne peut pas changer de boutique");
        }
        remplir(produit, request);
        return ProduitMapper.versResponse(produit);
    }

    @Transactional
    public void supprimer(Long id, String vendeurId, boolean estAdmin) {
        Produit produit = chercher(id);
        verifierBoutique(produit.getBoutiqueId(), vendeurId, estAdmin);
        if (produit.getQuantiteReservee() > 0) {
            throw new ConflitException("Produit réservé par des commandes en cours : suppression impossible");
        }
        produitRepository.delete(produit);
    }

    // ------------------------------------------------------------------- stock

    /**
     * Appelé par commande-service (synchrone) au moment de la commande.
     * Le stock disponible baisse, la quantité réservée augmente.
     */
    @Transactional
    public ProduitResponse reserver(Long id, int quantite) {
        Produit produit = chercher(id);
        if (produit.getStatut() != StatutProduit.EN_VENTE) {
            throw new ConflitException("Le produit '" + produit.getNom() + "' n'est pas en vente");
        }
        if (produit.getQuantiteStock() < quantite) {
            throw new ConflitException("Stock insuffisant pour '" + produit.getNom()
                    + "' : " + produit.getQuantiteStock() + " disponible(s)");
        }
        produit.setQuantiteStock(produit.getQuantiteStock() - quantite);
        produit.setQuantiteReservee(produit.getQuantiteReservee() + quantite);
        if (produit.getQuantiteStock() == 0) {
            produit.setStatut(StatutProduit.RUPTURE);
        }
        return ProduitMapper.versResponse(produit);
    }

    /**
     * Compensation : commande-service a réservé ce produit, puis la commande a échoué
     * (un autre produit était en rupture) ou a été annulée par le client.
     */
    @Transactional
    public ProduitResponse libererUneReservation(Long id, int quantite) {
        Produit produit = chercher(id);
        libererStock(List.of(new LigneEvent(id, quantite)));
        return ProduitMapper.versResponse(produit);
    }

    /** Événement paiement.refuse : la réservation est annulée, le stock revient. */
    @Transactional
    public void libererStock(List<LigneEvent> lignes) {
        for (LigneEvent ligne : lignes) {
            produitRepository.findById(ligne.produitId()).ifPresent(produit -> {
                int quantite = Math.min(ligne.quantite(), produit.getQuantiteReservee());
                produit.setQuantiteReservee(produit.getQuantiteReservee() - quantite);
                produit.setQuantiteStock(produit.getQuantiteStock() + quantite);
                if (produit.getStatut() == StatutProduit.RUPTURE && produit.getQuantiteStock() > 0) {
                    produit.setStatut(StatutProduit.EN_VENTE);
                }
            });
        }
    }

    /** Événement paiement.valide : la réservation devient une vente définitive. */
    @Transactional
    public void confirmerStock(List<LigneEvent> lignes) {
        for (LigneEvent ligne : lignes) {
            produitRepository.findById(ligne.produitId()).ifPresent(produit -> {
                int quantite = Math.min(ligne.quantite(), produit.getQuantiteReservee());
                produit.setQuantiteReservee(produit.getQuantiteReservee() - quantite);
            });
        }
    }

    // ----------------------------------------------------------------- privées

    private Produit chercher(Long id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Produit " + id + " introuvable"));
    }

    private void remplir(Produit produit, ProduitRequest request) {
        produit.setBoutiqueId(request.boutiqueId());
        produit.setNom(request.nom());
        produit.setDescription(request.description());
        produit.setPrix(request.prix());
        produit.setQuantiteStock(request.quantiteStock());
        produit.setImageUrl(request.imageUrl());
        produit.setCategorie(categorieService.chercher(request.categorieId()));
        if (request.statut() != null) {
            produit.setStatut(request.statut());
        }
        if (produit.getStatut() == StatutProduit.EN_VENTE && produit.getQuantiteStock() == 0) {
            produit.setStatut(StatutProduit.RUPTURE);
        }
    }

    /**
     * Appel synchrone à boutique-service (OpenFeign) :
     * la boutique doit exister, être validée par l'admin et appartenir au vendeur.
     */
    private void verifierBoutique(Long boutiqueId, String vendeurId, boolean estAdmin) {
        BoutiqueDto boutique = boutiqueClient.getBoutique(boutiqueId);

        if (boutique == null) {
            throw new RessourceIntrouvableException("Boutique " + boutiqueId + " introuvable");
        }
        if (BoutiqueDto.INDISPONIBLE.equals(boutique.statut())) {
            throw new ServiceIndisponibleException("boutique-service ne répond pas, réessayez plus tard");
        }
        if (!BoutiqueDto.VALIDEE.equals(boutique.statut())) {
            throw new ConflitException("La boutique n'est pas encore validée par l'administrateur");
        }
        if (!estAdmin && !vendeurId.equals(boutique.vendeurKeycloakId())) {
            throw new AccesInterditException("Cette boutique ne vous appartient pas");
        }
    }
}
