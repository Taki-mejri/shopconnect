package tn.esprit.shopconnect.commande.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import tn.esprit.shopconnect.commande.entity.StatutCommande;

/** Lu aussi par paiement-service et avis-service (GET /api/commandes/{id}). */
public record CommandeResponse(
        Long id,
        String clientId,
        Long boutiqueId,
        String adresseLivraison,
        BigDecimal montantTotal,
        StatutCommande statut,
        LocalDateTime dateCommande,
        List<LigneCommandeResponse> lignes) {
}
