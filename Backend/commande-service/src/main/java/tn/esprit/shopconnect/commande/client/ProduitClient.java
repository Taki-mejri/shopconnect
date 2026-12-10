package tn.esprit.shopconnect.commande.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import tn.esprit.shopconnect.commande.dto.ProduitDto;
import tn.esprit.shopconnect.commande.dto.ReservationRequest;

/** Appels synchrones vers produit-service pour bloquer ou rendre du stock. */
@FeignClient(name = "produit-service", path = "/api/produits", fallbackFactory = ProduitClientFallbackFactory.class)
public interface ProduitClient {

    @PatchMapping("/{id}/reservation")
    ProduitDto reserver(@PathVariable("id") Long id, @RequestBody ReservationRequest request);

    @PatchMapping("/{id}/liberation")
    ProduitDto liberer(@PathVariable("id") Long id, @RequestBody ReservationRequest request);
}
