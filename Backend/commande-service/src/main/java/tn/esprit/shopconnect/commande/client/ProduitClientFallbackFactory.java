package tn.esprit.shopconnect.commande.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.commande.dto.ProduitDto;
import tn.esprit.shopconnect.commande.dto.ReservationRequest;

/**
 * Stock insuffisant → produit-service répond 409 → on renvoie 409 avec son message.
 * produit-service arrêté → 503.
 */
@Component
public class ProduitClientFallbackFactory implements FallbackFactory<ProduitClient> {

    @Override
    public ProduitClient create(Throwable cause) {
        return new ProduitClient() {
            @Override
            public ProduitDto reserver(Long id, ReservationRequest request) {
                throw FeignErreurs.traduire(cause, "produit-service");
            }

            @Override
            public ProduitDto liberer(Long id, ReservationRequest request) {
                throw FeignErreurs.traduire(cause, "produit-service");
            }
        };
    }
}
