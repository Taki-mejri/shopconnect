package tn.esprit.shopconnect.panier.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Lu aussi par commande-service (GET /api/paniers/{clientId}). */
public record PanierResponse(
        Long id,
        String clientId,
        Long boutiqueId,
        BigDecimal total,
        LocalDateTime dateMaj,
        List<LignePanierResponse> lignes) {
}
