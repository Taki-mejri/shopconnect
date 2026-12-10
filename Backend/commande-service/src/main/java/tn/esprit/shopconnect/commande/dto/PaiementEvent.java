package tn.esprit.shopconnect.commande.dto;

/** Reçu sur "paiement.valide" / "paiement.refuse" : seuls ces champs sont utiles ici. */
public record PaiementEvent(Long paiementId, Long commandeId, String statut) {
}
