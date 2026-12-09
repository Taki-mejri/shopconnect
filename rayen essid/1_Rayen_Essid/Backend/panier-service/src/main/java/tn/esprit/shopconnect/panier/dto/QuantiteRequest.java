package tn.esprit.shopconnect.panier.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record QuantiteRequest(
        @NotNull(message = "la quantité est obligatoire")
        @Positive(message = "la quantité doit être supérieure à 0") Integer quantite) {
}
