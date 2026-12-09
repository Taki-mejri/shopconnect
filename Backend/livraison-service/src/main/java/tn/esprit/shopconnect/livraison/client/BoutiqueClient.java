package tn.esprit.shopconnect.livraison.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.shopconnect.livraison.dto.BoutiqueDto;

/** Appel synchrone vers boutique-service : à qui appartient la boutique qui expédie ? */
@FeignClient(name = "boutique-service", path = "/api/boutiques", fallbackFactory = BoutiqueClientFallbackFactory.class)
public interface BoutiqueClient {

    @GetMapping("/{id}")
    BoutiqueDto getBoutique(@PathVariable("id") Long id);
}
