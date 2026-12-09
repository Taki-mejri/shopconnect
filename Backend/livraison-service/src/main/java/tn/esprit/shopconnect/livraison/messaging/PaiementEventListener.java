package tn.esprit.shopconnect.livraison.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.livraison.dto.PaiementEvent;
import tn.esprit.shopconnect.livraison.service.LivraisonService;

/** paiement.valide → la boutique doit préparer le colis. */
@Component
public class PaiementEventListener {

    private final LivraisonService livraisonService;

    public PaiementEventListener(LivraisonService livraisonService) {
        this.livraisonService = livraisonService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_PAIEMENT_VALIDE)
    public void surPaiementValide(PaiementEvent event) {
        livraisonService.creerDepuisPaiement(event);
    }
}
