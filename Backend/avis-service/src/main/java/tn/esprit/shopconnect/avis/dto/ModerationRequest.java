package tn.esprit.shopconnect.avis.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.shopconnect.avis.document.StatutAvis;

public record ModerationRequest(@NotNull(message = "le statut est obligatoire") StatutAvis statut) {
}
