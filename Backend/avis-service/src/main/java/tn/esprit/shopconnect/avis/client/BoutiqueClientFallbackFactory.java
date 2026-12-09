package tn.esprit.shopconnect.avis.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.avis.dto.BoutiqueDto;

@Component
public class BoutiqueClientFallbackFactory implements FallbackFactory<BoutiqueClient> {

    @Override
    public BoutiqueClient create(Throwable cause) {
        return new BoutiqueClient() {
            @Override
            public BoutiqueDto getBoutique(Long id) {
                throw FeignErreurs.traduire(cause, "boutique-service");
            }
        };
    }
}
