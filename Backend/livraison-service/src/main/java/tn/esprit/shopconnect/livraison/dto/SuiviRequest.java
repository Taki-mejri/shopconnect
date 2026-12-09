package tn.esprit.shopconnect.livraison.dto;

import jakarta.validation.constraints.NotBlank;

public record SuiviRequest(
        @NotBlank(message = "l'étape est obligatoire") String etape,
        String commentaire) {
}
