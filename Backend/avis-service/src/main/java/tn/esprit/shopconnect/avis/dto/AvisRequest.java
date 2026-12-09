package tn.esprit.shopconnect.avis.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AvisRequest(
        @NotNull(message = "produitId est obligatoire") Long produitId,
        @NotNull(message = "commandeId est obligatoire") Long commandeId,
        @NotNull(message = "la note est obligatoire")
        @Min(value = 1, message = "la note va de 1 à 5")
        @Max(value = 5, message = "la note va de 1 à 5") Integer note,
        @Size(max = 1000, message = "1000 caractères maximum") String commentaire) {
}
