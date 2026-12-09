package tn.esprit.shopconnect.avis.dto;

import java.util.List;

/** Réponse de commande-service (GET /api/commandes/{id}). */
public record CommandeDto(Long id, String clientId, Long boutiqueId, String statut, List<LigneDto> lignes) {

    public static final String LIVREE = "LIVREE";

    public record LigneDto(Long produitId, Integer quantite) {
    }
}
