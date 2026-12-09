package tn.esprit.shopconnect.produit.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.produit.dto.BoutiqueDto;

/**
 * Exécuté par le circuit breaker (Resilience4j) quand boutique-service est en panne
 * ou trop lent. On renvoie une boutique au statut INDISPONIBLE :
 * le service métier répond alors 503 au lieu de planter.
 */
@Component
public class BoutiqueClientFallbackFactory implements FallbackFactory<BoutiqueClient> {

    private static final Logger log = LoggerFactory.getLogger(BoutiqueClientFallbackFactory.class);

    @Override
    public BoutiqueClient create(Throwable cause) {
        return id -> {
            log.warn("boutique-service indisponible pour la boutique {} : {}", id, cause.getMessage());
            return new BoutiqueDto(id, null, null, BoutiqueDto.INDISPONIBLE);
        };
    }
}
