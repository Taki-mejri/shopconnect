package tn.esprit.shopconnect.produit.messaging;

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
 * Communication asynchrone.
 * Tous les services publient sur le même exchange "shopconnect.events" avec une
 * clé (ex. "paiement.refuse"). Chaque service consommateur a SA propre file durable,
 * liée aux clés qui l'intéressent : un message n'est pas perdu si le service est arrêté.
 */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "shopconnect.events";

    public static final String QUEUE_PAIEMENT_REFUSE = "produit.paiement-refuse";
    public static final String QUEUE_PAIEMENT_VALIDE = "produit.paiement-valide";

    @Bean
    public TopicExchange shopconnectExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue paiementRefuseQueue() {
        return QueueBuilder.durable(QUEUE_PAIEMENT_REFUSE).build();
    }

    @Bean
    public Queue paiementValideQueue() {
        return QueueBuilder.durable(QUEUE_PAIEMENT_VALIDE).build();
    }

    @Bean
    public Binding paiementRefuseBinding() {
        return BindingBuilder.bind(paiementRefuseQueue()).to(shopconnectExchange()).with("paiement.refuse");
    }

    @Bean
    public Binding paiementValideBinding() {
        return BindingBuilder.bind(paiementValideQueue()).to(shopconnectExchange()).with("paiement.valide");
    }

    /** Les messages circulent en JSON (lisibles dans la console RabbitMQ). */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
