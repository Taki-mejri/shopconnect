package tn.esprit.shopconnect.commande.dto;

import java.math.BigDecimal;

public record LigneCommandeResponse(Long produitId, Integer quantite, BigDecimal prixUnitaire, BigDecimal sousTotal) {
}
