package tn.esprit.shopconnect.produit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * MS3 · produit-service (port 8083, MySQL produit_db).
 * Catalogue : catégories et produits, et réservation du stock.
 */
@SpringBootApplication
@EnableFeignClients
public class ProduitServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProduitServiceApplication.class, args);
    }
}
