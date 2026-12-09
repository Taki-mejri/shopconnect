package tn.esprit.shopconnect.panier.dto;

import java.math.BigDecimal;

public record TotalResponse(String clientId, int nombreArticles, BigDecimal total) {
}
