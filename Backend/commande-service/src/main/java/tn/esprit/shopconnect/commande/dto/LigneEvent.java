package tn.esprit.shopconnect.commande.dto;

import java.math.BigDecimal;

public record LigneEvent(Long produitId, Integer quantite, BigDecimal prixUnitaire) {
}
