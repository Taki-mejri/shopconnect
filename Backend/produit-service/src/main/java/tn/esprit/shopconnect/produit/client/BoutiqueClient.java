package tn.esprit.shopconnect.produit.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.shopconnect.produit.dto.BoutiqueDto;

/**
 * Appel synchrone vers boutique-service.
 *  - name = nom dans Eureka (pas d'adresse IP codée en dur)
 *  - dismiss404 = true : si la boutique n'existe pas, on reçoit null (pas d'exception)
 *  - fallbackFactory : réponse de secours si le service est en panne (circuit breaker)
 */
@FeignClient(name = "boutique-service", path = "/api/boutiques",
        dismiss404 = true, fallbackFactory = BoutiqueClientFallbackFactory.class)
public interface BoutiqueClient {

    @GetMapping("/{id}")
    BoutiqueDto getBoutique(@PathVariable("id") Long id);
}
