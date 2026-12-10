package tn.esprit.shopconnect.commande.dto;

/** Envoyé à produit-service : PATCH /api/produits/{id}/reservation ou /liberation. */
public record ReservationRequest(Integer quantite) {
}
