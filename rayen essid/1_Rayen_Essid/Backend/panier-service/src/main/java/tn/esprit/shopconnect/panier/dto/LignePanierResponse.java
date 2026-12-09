package tn.esprit.shopconnect.panier.dto;

import java.math.BigDecimal;

public record LignePanierResponse(Long produitId, Integer quantite, BigDecimal prixUnitaire, BigDecimal sousTotal) {
}
