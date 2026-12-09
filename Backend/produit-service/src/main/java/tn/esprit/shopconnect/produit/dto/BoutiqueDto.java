package tn.esprit.shopconnect.produit.dto;

/**
 * Réponse de boutique-service (GET /api/boutiques/{id}).
 * On ne garde que les champs utiles à produit-service.
 */
public record BoutiqueDto(Long id, String nom, String vendeurKeycloakId, String statut) {

    /** Statut "fictif" renvoyé par le fallback quand boutique-service ne répond pas. */
    public static final String INDISPONIBLE = "INDISPONIBLE";

    public static final String VALIDEE = "VALIDEE";
}
