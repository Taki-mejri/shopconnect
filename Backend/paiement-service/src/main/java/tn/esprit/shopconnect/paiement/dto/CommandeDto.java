package tn.esprit.shopconnect.paiement.dto;

import java.math.BigDecimal;
import java.util.List;

/** Réponse de commande-service (GET /api/commandes/{id}). */
public record CommandeDto(
        Long id,
        String clientId,
        Long boutiqueId,
        String adresseLivraison,
        BigDecimal montantTotal,
        String statut,
        List<LigneDto> lignes) {

    public static final String EN_ATTENTE_PAIEMENT = "EN_ATTENTE_PAIEMENT";

    public record LigneDto(Long produitId, Integer quantite) {
    }
}
