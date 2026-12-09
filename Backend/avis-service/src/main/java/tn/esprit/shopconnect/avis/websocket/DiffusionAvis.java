package tn.esprit.shopconnect.avis.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.avis.dto.AvisResponse;

/** Pousse un avis (ou une réponse) à tous les navigateurs abonnés. */
@Component
public class DiffusionAvis {

    public static final String NOUVEL_AVIS = "NOUVEL_AVIS";
    public static final String NOUVELLE_REPONSE = "NOUVELLE_REPONSE";

    private final SimpMessagingTemplate messagingTemplate;

    public DiffusionAvis(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void diffuser(String type, AvisResponse avis) {
        AvisTempsReel message = new AvisTempsReel(type, avis);
        messagingTemplate.convertAndSend("/topic/produits/" + avis.produitId(), message);
        messagingTemplate.convertAndSend("/topic/boutiques/" + avis.boutiqueId(), message);
    }
}
