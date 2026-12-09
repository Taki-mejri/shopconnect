package tn.esprit.shopconnect.paiement.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.paiement.dto.CommandeCreeeEvent;
import tn.esprit.shopconnect.paiement.service.PaiementService;

/** commande.creee → un paiement EN_ATTENTE est préparé pour le client. */
@Component
public class CommandeEventListener {

    private final PaiementService paiementService;

    public CommandeEventListener(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_COMMANDE_CREEE)
    public void surCommandeCreee(CommandeCreeeEvent event) {
        paiementService.creerEnAttente(event);
    }
}
