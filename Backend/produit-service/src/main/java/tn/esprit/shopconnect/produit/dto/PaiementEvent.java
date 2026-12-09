package tn.esprit.shopconnect.produit.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Événement publié par paiement-service (clés "paiement.valide" et "paiement.refuse").
 * Contrat commun : Documentation/API/evenements.md
 */
public record PaiementEvent(
        Long paiementId,
        Long commandeId,
        String clientId,
        BigDecimal montant,
        String statut,
        List<LigneEvent> lignes) {
}
