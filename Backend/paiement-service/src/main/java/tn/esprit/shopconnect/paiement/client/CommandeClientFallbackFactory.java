package tn.esprit.shopconnect.paiement.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.paiement.dto.CommandeDto;

@Component
public class CommandeClientFallbackFactory implements FallbackFactory<CommandeClient> {

    @Override
    public CommandeClient create(Throwable cause) {
        return new CommandeClient() {
            @Override
            public CommandeDto getCommande(Long id) {
                throw FeignErreurs.traduire(cause, "commande-service");
            }
        };
    }
}
