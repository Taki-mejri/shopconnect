package tn.esprit.shopconnect.commande.dto;

import java.math.BigDecimal;

/** Réponse de produit-service après une réservation : le prix fait foi. */
public record ProduitDto(Long id, Long boutiqueId, String nom, BigDecimal prix) {
}
