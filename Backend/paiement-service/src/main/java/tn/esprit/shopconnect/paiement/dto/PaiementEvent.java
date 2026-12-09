package tn.esprit.shopconnect.paiement.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Publié sur "paiement.valide" ou "paiement.refuse" (contrat : Documentation/API/evenements.md).
 * Il transporte tout ce dont les consommateurs ont besoin, pour qu'ils n'aient pas
 * à rappeler commande-service sans jeton utilisateur.
 */
public record PaiementEvent(
        Long paiementId,
        Long commandeId,
        String clientId,
        BigDecimal montant,
        String statut,
        Long boutiqueId,
        String adresseLivraison,
        List<LigneEvent> lignes) {

    public record LigneEvent(Long produitId, Integer quantite) {
    }
}
