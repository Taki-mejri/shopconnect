package tn.esprit.shopconnect.panier.dto;

import java.math.BigDecimal;

/** Réponse de produit-service (GET /api/produits/{id}) : seulement les champs utiles ici. */
public record ProduitDto(Long id, Long boutiqueId, String nom, BigDecimal prix, Integer quantiteStock, String statut) {

    public static final String EN_VENTE = "EN_VENTE";
}
