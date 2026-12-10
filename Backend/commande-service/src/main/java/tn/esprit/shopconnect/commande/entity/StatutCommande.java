package tn.esprit.shopconnect.commande.entity;

/** Cycle de vie : EN_ATTENTE_PAIEMENT → PAYEE → EXPEDIEE → LIVREE (ou ANNULEE). */
public enum StatutCommande {
    EN_ATTENTE_PAIEMENT,
    PAYEE,
    EXPEDIEE,
    LIVREE,
    ANNULEE
}
