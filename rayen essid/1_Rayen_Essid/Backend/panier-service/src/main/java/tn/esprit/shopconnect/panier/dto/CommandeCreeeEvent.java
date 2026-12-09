package tn.esprit.shopconnect.panier.dto;

import java.math.BigDecimal;

/**
 * Événement "commande.creee" publié par commande-service.
 * panier-service n'a besoin que du client, pour vider son panier.
 * (Les autres champs du message sont ignorés.)
 */
public record CommandeCreeeEvent(Long commandeId, String clientId, Long boutiqueId, BigDecimal montantTotal) {
}
