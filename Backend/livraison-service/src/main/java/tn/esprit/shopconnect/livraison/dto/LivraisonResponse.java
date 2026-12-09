package tn.esprit.shopconnect.livraison.dto;

import java.time.LocalDate;
import java.util.List;

import tn.esprit.shopconnect.livraison.entity.StatutLivraison;

public record LivraisonResponse(
        Long id,
        Long commandeId,
        String clientId,
        Long boutiqueId,
        String adresse,
        String transporteur,
        String numeroSuivi,
        StatutLivraison statut,
        LocalDate dateExpedition,
        List<SuiviResponse> suivis) {
}
