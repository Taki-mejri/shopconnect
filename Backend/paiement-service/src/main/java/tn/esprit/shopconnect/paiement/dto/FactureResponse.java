package tn.esprit.shopconnect.paiement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FactureResponse(
        Long id,
        String numero,
        BigDecimal montantHT,
        BigDecimal tva,
        BigDecimal montantTTC,
        LocalDateTime dateEmission,
        Long paiementId,
        Long commandeId) {
}
