package tn.esprit.shopconnect.avis.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * TECHNOLOGIE AVANCÉE : WebSocket + STOMP.
 * Le navigateur ouvre une connexion permanente sur ws://<gateway>/ws, puis s'abonne :
 *  - /topic/produits/{produitId}   → nouveaux avis d'un produit (page produit)
 *  - /topic/boutiques/{boutiqueId} → avis et réponses d'une boutique (tableau de bord vendeur)
 * Le serveur "pousse" les nouveautés sans que le navigateur ait à rafraîchir.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Broker simple en mémoire : diffuse les messages envoyés vers /topic/...
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }
}
