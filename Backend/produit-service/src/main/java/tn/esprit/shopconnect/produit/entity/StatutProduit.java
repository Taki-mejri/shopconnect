package tn.esprit.shopconnect.produit.entity;

public enum StatutProduit {
    /** Créé par le vendeur, pas encore visible des clients. */
    BROUILLON,
    /** Visible et commandable. */
    EN_VENTE,
    /** Stock épuisé : visible mais non commandable. */
    RUPTURE
}
