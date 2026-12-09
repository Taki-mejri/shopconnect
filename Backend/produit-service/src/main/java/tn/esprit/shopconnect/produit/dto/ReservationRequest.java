package tn.esprit.shopconnect.produit.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Envoyé par commande-service : "bloque N unités de ce produit". */
public record ReservationRequest(
        @NotNull(message = "la quantité est obligatoire")
        @Positive(message = "la quantité doit être supérieure à 0") Integer quantite) {
}
