package tn.esprit.shopconnect.avis.websocket;

import tn.esprit.shopconnect.avis.dto.AvisResponse;

/** Message envoyé aux navigateurs abonnés (type = NOUVEL_AVIS ou NOUVELLE_REPONSE). */
public record AvisTempsReel(String type, AvisResponse avis) {
}
