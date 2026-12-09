package tn.esprit.shopconnect.panier.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AjoutLigneRequest(
        @NotNull(message = "produitId est obligatoire") Long produitId,
        @NotNull(message = "la quantité est obligatoire")
        @Positive(message = "la quantité doit être supérieure à 0") Integer quantite) {
}
