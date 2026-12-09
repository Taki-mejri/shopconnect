package tn.esprit.shopconnect.livraison;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * MS6 · livraison-service (port 8086, MySQL livraison_db).
 * Une commande payée devient une livraison, suivie étape par étape jusqu'au client.
 */
@SpringBootApplication
@EnableFeignClients
public class LivraisonServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LivraisonServiceApplication.class, args);
    }
}
