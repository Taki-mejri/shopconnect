package tn.esprit.shopconnect.paiement.messaging;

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
    public static final String QUEUE_COMMANDE_CREEE = "paiement.commande-creee";

    // Clés de routage publiées par ce service
    public static final String PAIEMENT_VALIDE = "paiement.valide";
    public static final String PAIEMENT_REFUSE = "paiement.refuse";

    @Bean
    public TopicExchange shopconnectExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue fileCommandeCreee() {
        return QueueBuilder.durable(QUEUE_COMMANDE_CREEE).build();
    }

    @Bean
    public Binding liaisonCommandeCreee() {
        return BindingBuilder.bind(fileCommandeCreee()).to(shopconnectExchange()).with("commande.creee");
    }

    /** Les messages circulent en JSON (lisibles dans la console RabbitMQ). */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
