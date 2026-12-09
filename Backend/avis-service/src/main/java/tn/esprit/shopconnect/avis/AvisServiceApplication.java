package tn.esprit.shopconnect.avis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * MS7 · avis-service (port 8087, MongoDB avis_db).
 * Avis sur les produits reçus, réponses des vendeurs, diffusés en temps réel par WebSocket.
 */
@SpringBootApplication
@EnableFeignClients
public class AvisServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AvisServiceApplication.class, args);
    }
}
