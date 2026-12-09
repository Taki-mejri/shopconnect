package tn.esprit.shopconnect.paiement.dto;

import java.math.BigDecimal;

/** Reçu sur "commande.creee" : de quoi créer le paiement en attente. */
public record CommandeCreeeEvent(Long commandeId, String clientId, Long boutiqueId, BigDecimal montantTotal) {
}
