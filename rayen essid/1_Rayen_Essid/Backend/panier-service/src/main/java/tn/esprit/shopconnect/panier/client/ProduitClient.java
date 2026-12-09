package tn.esprit.shopconnect.panier.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.shopconnect.panier.dto.ProduitDto;

/**
 * Appel synchrone vers produit-service, trouvé par son nom dans Eureka.
 * En cas d'erreur, le fallback traduit la réponse (404, 409, 503...).
 */
@FeignClient(name = "produit-service", path = "/api/produits", fallbackFactory = ProduitClientFallbackFactory.class)
public interface ProduitClient {

    @GetMapping("/{id}")
    ProduitDto getProduit(@PathVariable("id") Long id);
}
