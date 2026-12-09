package tn.esprit.shopconnect.produit.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.produit.dto.PaiementEvent;
import tn.esprit.shopconnect.produit.service.ProduitService;

/**
 * Consommateur RabbitMQ :
 *  - paiement.refuse → le stock réservé redevient disponible
 *  - paiement.valide → la réservation devient une vente définitive
 */
@Component
public class PaiementEventListener {

    private static final Logger log = LoggerFactory.getLogger(PaiementEventListener.class);

    private final ProduitService produitService;

    public PaiementEventListener(ProduitService produitService) {
        this.produitService = produitService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_PAIEMENT_REFUSE)
    public void surPaiementRefuse(PaiementEvent event) {
        log.info("paiement.refuse reçu pour la commande {} : libération du stock", event.commandeId());
        produitService.libererStock(event.lignes());
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_PAIEMENT_VALIDE)
    public void surPaiementValide(PaiementEvent event) {
        log.info("paiement.valide reçu pour la commande {} : vente confirmée", event.commandeId());
        produitService.confirmerStock(event.lignes());
    }
}
