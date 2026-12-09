package tn.esprit.shopconnect.produit.dto;

/** Une ligne de commande transportée dans les événements RabbitMQ. */
public record LigneEvent(Long produitId, Integer quantite) {
}
