package tn.esprit.shopconnect.avis.dto;

import java.time.LocalDateTime;
import java.util.List;

import tn.esprit.shopconnect.avis.document.StatutAvis;

public record AvisResponse(
        String id,
        Long produitId,
        String clientId,
        Long commandeId,
        Long boutiqueId,
        Integer note,
        String commentaire,
        StatutAvis statut,
        LocalDateTime dateCreation,
        List<ReponseResponse> reponses) {
}
