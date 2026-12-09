package tn.esprit.shopconnect.paiement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import tn.esprit.shopconnect.paiement.entity.ModePaiement;
import tn.esprit.shopconnect.paiement.entity.StatutPaiement;

public record PaiementResponse(
        Long id,
        Long commandeId,
        String clientId,
        BigDecimal montant,
        ModePaiement mode,
        StatutPaiement statut,
        String reference,
        LocalDateTime datePaiement,
        String numeroFacture) {
}
