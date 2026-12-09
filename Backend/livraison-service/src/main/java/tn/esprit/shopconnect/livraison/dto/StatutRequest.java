package tn.esprit.shopconnect.livraison.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.shopconnect.livraison.entity.StatutLivraison;

/** Pour EXPEDIEE, le transporteur et le numéro de suivi sont obligatoires. */
public record StatutRequest(
        @NotNull(message = "le statut est obligatoire") StatutLivraison statut,
        String transporteur,
        String numeroSuivi,
        String commentaire) {
}
