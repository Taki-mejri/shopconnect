package tn.esprit.shopconnect.panier;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * MS1 · panier-service (port 8081, MySQL panier_db).
 * Le panier du client : ajouter, modifier, retirer des produits avant de commander.
 */
@SpringBootApplication
@EnableFeignClients
public class PanierServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PanierServiceApplication.class, args);
    }
}
