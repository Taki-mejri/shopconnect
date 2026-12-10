package tn.esprit.shopconnect.commande.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.shopconnect.commande.dto.PanierDto;

/** Appel synchrone vers panier-service, avec le jeton du client (FeignConfig). */
@FeignClient(name = "panier-service", path = "/api/paniers", fallbackFactory = PanierClientFallbackFactory.class)
public interface PanierClient {

    @GetMapping("/{clientId}")
    PanierDto getPanier(@PathVariable("clientId") String clientId);
}
