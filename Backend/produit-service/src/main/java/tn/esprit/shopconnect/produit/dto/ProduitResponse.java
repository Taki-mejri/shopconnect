package tn.esprit.shopconnect.produit.dto;

import java.math.BigDecimal;

import tn.esprit.shopconnect.produit.entity.StatutProduit;

/** Ce que l'API renvoie : jamais l'entité JPA directement. */
public record ProduitResponse(
        Long id,
        Long boutiqueId,
        String nom,
        String description,
        BigDecimal prix,
        Integer quantiteStock,
        Integer quantiteReservee,
        String imageUrl,
        StatutProduit statut,
        Long categorieId,
        String categorieNom) {
}
