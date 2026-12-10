package tn.esprit.shopconnect.commande.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.commande.dto.PanierDto;

@Component
public class PanierClientFallbackFactory implements FallbackFactory<PanierClient> {

    @Override
    public PanierClient create(Throwable cause) {
        return new PanierClient() {
            @Override
            public PanierDto getPanier(String clientId) {
                throw FeignErreurs.traduire(cause, "panier-service");
            }
        };
    }
}
