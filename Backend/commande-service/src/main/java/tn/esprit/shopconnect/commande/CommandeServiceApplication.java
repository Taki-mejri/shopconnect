package tn.esprit.shopconnect.commande;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * MS4 · commande-service (port 8084, MySQL commande_db).
 * Transforme le panier en commande et suit son statut jusqu'à la livraison.
 */
@SpringBootApplication
@EnableFeignClients
public class CommandeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommandeServiceApplication.class, args);
    }
}
