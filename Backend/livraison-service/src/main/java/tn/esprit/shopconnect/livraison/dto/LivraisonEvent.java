package tn.esprit.shopconnect.livraison.dto;

/** Publié sur "livraison.expediee" et "livraison.livree". */
public record LivraisonEvent(Long livraisonId, Long commandeId, String clientId, String statut) {
}
