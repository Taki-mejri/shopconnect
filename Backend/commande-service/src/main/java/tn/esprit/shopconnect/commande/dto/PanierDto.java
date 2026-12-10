package tn.esprit.shopconnect.commande.dto;

import java.math.BigDecimal;
import java.util.List;

/** Réponse de panier-service (GET /api/paniers/{clientId}). */
public record PanierDto(Long id, String clientId, Long boutiqueId, BigDecimal total, List<LignePanierDto> lignes) {

    public record LignePanierDto(Long produitId, Integer quantite, BigDecimal prixUnitaire) {
    }
}
