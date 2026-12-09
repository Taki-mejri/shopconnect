package tn.esprit.shopconnect.panier.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.panier.dto.CommandeCreeeEvent;
import tn.esprit.shopconnect.panier.service.PanierService;

/** commande.creee → la commande est passée : le panier du client est vidé. */
@Component
public class CommandeEventListener {

    private static final Logger log = LoggerFactory.getLogger(CommandeEventListener.class);

    private final PanierService panierService;

    public CommandeEventListener(PanierService panierService) {
        this.panierService = panierService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_COMMANDE_CREEE)
    public void surCommandeCreee(CommandeCreeeEvent event) {
        log.info("commande.creee reçu (commande {}) : panier du client vidé", event.commandeId());
        panierService.vider(event.clientId());
    }
}
