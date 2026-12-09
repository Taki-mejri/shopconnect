package tn.esprit.shopconnect.paiement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * MS5 · paiement-service (port 8085, PostgreSQL paiement_db).
 * Paiement (simulé) d'une commande, puis émission de sa facture.
 */
@SpringBootApplication
@EnableFeignClients
public class PaiementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaiementServiceApplication.class, args);
    }
}
