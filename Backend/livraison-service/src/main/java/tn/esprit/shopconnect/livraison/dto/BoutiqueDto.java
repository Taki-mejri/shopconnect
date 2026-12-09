package tn.esprit.shopconnect.livraison.dto;

/** Réponse de boutique-service (GET /api/boutiques/{id}). */
public record BoutiqueDto(Long id, String nom, String vendeurKeycloakId, String statut) {
}
