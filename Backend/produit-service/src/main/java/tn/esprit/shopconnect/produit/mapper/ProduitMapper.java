package tn.esprit.shopconnect.produit.mapper;

import tn.esprit.shopconnect.produit.dto.CategorieResponse;
import tn.esprit.shopconnect.produit.dto.ProduitResponse;
import tn.esprit.shopconnect.produit.entity.Categorie;
import tn.esprit.shopconnect.produit.entity.Produit;

/** Conversion entité → DTO (ce qui sort de l'API). */
public final class ProduitMapper {

    private ProduitMapper() {
    }

    public static ProduitResponse versResponse(Produit p) {
        return new ProduitResponse(
                p.getId(),
                p.getBoutiqueId(),
                p.getNom(),
                p.getDescription(),
                p.getPrix(),
                p.getQuantiteStock(),
                p.getQuantiteReservee(),
                p.getImageUrl(),
                p.getStatut(),
                p.getCategorie().getId(),
                p.getCategorie().getNom());
    }

    public static CategorieResponse versResponse(Categorie c) {
        return new CategorieResponse(c.getId(), c.getNom(), c.getDescription());
    }
}
