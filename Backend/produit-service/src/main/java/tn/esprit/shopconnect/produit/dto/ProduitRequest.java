package tn.esprit.shopconnect.produit.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import tn.esprit.shopconnect.produit.entity.StatutProduit;

/** Données envoyées par le vendeur pour créer ou modifier un produit. */
public record ProduitRequest(
        @NotNull(message = "boutiqueId est obligatoire") Long boutiqueId,
        @NotBlank(message = "le nom est obligatoire") String nom,
        String description,
        @NotNull(message = "le prix est obligatoire")
        @DecimalMin(value = "0.001", message = "le prix doit être positif") BigDecimal prix,
        @NotNull(message = "la quantité en stock est obligatoire")
        @PositiveOrZero(message = "la quantité ne peut pas être négative") Integer quantiteStock,
        String imageUrl,
        @NotNull(message = "categorieId est obligatoire") Long categorieId,
        /** Facultatif : BROUILLON par défaut. */
        StatutProduit statut) {
}
