package tn.esprit.shopconnect.paiement.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.shopconnect.paiement.dto.CommandeDto;

/** Appel synchrone vers commande-service, avec le jeton du client (FeignConfig). */
@FeignClient(name = "commande-service", path = "/api/commandes", fallbackFactory = CommandeClientFallbackFactory.class)
public interface CommandeClient {

    @GetMapping("/{id}")
    CommandeDto getCommande(@PathVariable("id") Long id);
}
