package tn.esprit.shopconnect.paiement.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.shopconnect.paiement.entity.ModePaiement;

/**
 * Paiement SIMULÉ (aucune vraie banque).
 * Carte de test refusée : tout numéro se terminant par 0002 (ex. 4000 0000 0000 0002).
 */
public record ConfirmationRequest(
        @NotNull(message = "le mode de paiement est obligatoire") ModePaiement mode,
        String numeroCarte) {
}
