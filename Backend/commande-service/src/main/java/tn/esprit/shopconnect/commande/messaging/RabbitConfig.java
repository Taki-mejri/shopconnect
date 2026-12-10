package tn.esprit.shopconnect.commande.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Communication asynchrone (contrat : Documentation/API/evenements.md).
 * Tous les services publient sur l'exchange "shopconnect.events" ; ce service a
 * ses propres files durables, liées aux événements qui l'intéressent.
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "shopconnect.events";

    // Files consommées par ce service
    public static final String QUEUE_PAIEMENT_VALIDE = "commande.paiement-valide";
    public static final String QUEUE_PAIEMENT_REFUSE = "commande.paiement-refuse";
    public static final String QUEUE_LIVRAISON_EXPEDIEE = "commande.livraison-expediee";
    public static final String QUEUE_LIVRAISON_LIVREE = "commande.livraison-livree";

    // Clés de routage publiées par ce service
    public static final String COMMANDE_CREEE = "commande.creee";

    @Bean
    public TopicExchange shopconnectExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue filePaiementValide() {
        return QueueBuilder.durable(QUEUE_PAIEMENT_VALIDE).build();
    }

    @Bean
    public Binding liaisonPaiementValide() {
        return BindingBuilder.bind(filePaiementValide()).to(shopconnectExchange()).with("paiement.valide");
    }

    @Bean
    public Queue filePaiementRefuse() {
        return QueueBuilder.durable(QUEUE_PAIEMENT_REFUSE).build();
    }

    @Bean
    public Binding liaisonPaiementRefuse() {
        return BindingBuilder.bind(filePaiementRefuse()).to(shopconnectExchange()).with("paiement.refuse");
    }

    @Bean
    public Queue fileLivraisonExpediee() {
        return QueueBuilder.durable(QUEUE_LIVRAISON_EXPEDIEE).build();
    }

    @Bean
    public Binding liaisonLivraisonExpediee() {
        return BindingBuilder.bind(fileLivraisonExpediee()).to(shopconnectExchange()).with("livraison.expediee");
    }

    @Bean
    public Queue fileLivraisonLivree() {
        return QueueBuilder.durable(QUEUE_LIVRAISON_LIVREE).build();
    }

    @Bean
    public Binding liaisonLivraisonLivree() {
        return BindingBuilder.bind(fileLivraisonLivree()).to(shopconnectExchange()).with("livraison.livree");
    }

    /** Les messages circulent en JSON (lisibles dans la console RabbitMQ). */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
