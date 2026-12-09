package tn.esprit.shopconnect.avis.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.shopconnect.avis.dto.BoutiqueDto;

/** Appel synchrone vers boutique-service : le vendeur qui répond est-il le propriétaire ? */
@FeignClient(name = "boutique-service", path = "/api/boutiques", fallbackFactory = BoutiqueClientFallbackFactory.class)
public interface BoutiqueClient {

    @GetMapping("/{id}")
    BoutiqueDto getBoutique(@PathVariable("id") Long id);
}
