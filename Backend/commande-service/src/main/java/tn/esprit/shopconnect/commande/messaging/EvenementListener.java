package tn.esprit.shopconnect.commande.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.commande.dto.LivraisonEvent;
import tn.esprit.shopconnect.commande.dto.PaiementEvent;
import tn.esprit.shopconnect.commande.entity.StatutCommande;
import tn.esprit.shopconnect.commande.service.CommandeService;

/** Le statut de la commande suit les événements des autres services. */
@Component
public class EvenementListener {

    private final CommandeService commandeService;

    public EvenementListener(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_PAIEMENT_VALIDE)
    public void surPaiementValide(PaiementEvent event) {
        commandeService.changerStatut(event.commandeId(), StatutCommande.PAYEE);
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_PAIEMENT_REFUSE)
    public void surPaiementRefuse(PaiementEvent event) {
        // Le stock est rendu par produit-service, qui écoute le même événement
        commandeService.changerStatut(event.commandeId(), StatutCommande.ANNULEE);
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_LIVRAISON_EXPEDIEE)
    public void surLivraisonExpediee(LivraisonEvent event) {
        commandeService.changerStatut(event.commandeId(), StatutCommande.EXPEDIEE);
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_LIVRAISON_LIVREE)
    public void surLivraisonLivree(LivraisonEvent event) {
        commandeService.changerStatut(event.commandeId(), StatutCommande.LIVREE);
    }
}
