package tn.esprit.shopconnect.commande.dto;

import java.math.BigDecimal;
import java.util.List;

/** Publié sur "commande.creee" (contrat : Documentation/API/evenements.md). */
public record CommandeCreeeEvent(
        Long commandeId,
        String clientId,
        Long boutiqueId,
        BigDecimal montantTotal,
        List<LigneEvent> lignes) {
}
