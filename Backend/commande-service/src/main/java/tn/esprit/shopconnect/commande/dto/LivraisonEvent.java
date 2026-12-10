package tn.esprit.shopconnect.commande.dto;

/** Reçu sur "livraison.expediee" / "livraison.livree". */
public record LivraisonEvent(Long livraisonId, Long commandeId, String statut) {
}
