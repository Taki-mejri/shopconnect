package tn.esprit.shopconnect.commande.dto;

import jakarta.validation.constraints.NotBlank;

/** Le contenu vient du panier : le client n'envoie que l'adresse de livraison. */
public record CommandeRequest(@NotBlank(message = "l'adresse de livraison est obligatoire") String adresseLivraison) {
}
