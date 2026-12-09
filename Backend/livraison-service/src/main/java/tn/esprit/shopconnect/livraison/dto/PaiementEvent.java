package tn.esprit.shopconnect.livraison.dto;

/** Reçu sur "paiement.valide" : tout ce qu'il faut pour préparer la livraison. */
public record PaiementEvent(
        Long paiementId,
        Long commandeId,
        String clientId,
        String statut,
        Long boutiqueId,
        String adresseLivraison) {
}
