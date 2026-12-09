package tn.esprit.shopconnect.panier.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.panier.dto.ProduitDto;

/**
 * Exécuté par le circuit breaker quand l'appel à produit-service échoue :
 * produit inexistant → 404 ; service arrêté ou trop lent → 503.
 */
@Component
public class ProduitClientFallbackFactory implements FallbackFactory<ProduitClient> {

    @Override
    public ProduitClient create(Throwable cause) {
        return new ProduitClient() {
            @Override
            public ProduitDto getProduit(Long id) {
                throw FeignErreurs.traduire(cause, "produit-service");
            }
        };
    }
}
