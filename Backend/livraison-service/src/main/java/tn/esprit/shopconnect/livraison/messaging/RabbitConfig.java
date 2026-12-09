package tn.esprit.shopconnect.livraison.messaging;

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
    public static final String QUEUE_PAIEMENT_VALIDE = "livraison.paiement-valide";

    // Clés de routage publiées par ce service
    public static final String LIVRAISON_EXPEDIEE = "livraison.expediee";
    public static final String LIVRAISON_LIVREE = "livraison.livree";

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

    /** Les messages circulent en JSON (lisibles dans la console RabbitMQ). */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
