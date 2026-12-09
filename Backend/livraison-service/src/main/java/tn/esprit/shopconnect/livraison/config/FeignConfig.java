package tn.esprit.shopconnect.livraison.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;

/**
 * Propagation du jeton : quand ce service appelle un autre service avec Feign,
 * il recopie l'en-tête "Authorization: Bearer ..." reçu de l'utilisateur.
 * Le service appelé sait ainsi qui fait la demande.
 */
@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor propagationJetonInterceptor() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributs) {
                String jeton = attributs.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (jeton != null) {
                    template.header(HttpHeaders.AUTHORIZATION, jeton);
                }
            }
        };
    }
}
