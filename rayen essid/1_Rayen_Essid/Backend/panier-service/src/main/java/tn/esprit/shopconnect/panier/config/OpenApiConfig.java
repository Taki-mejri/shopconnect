package tn.esprit.shopconnect.panier.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * Documentation Swagger : http://localhost:8081/swagger-ui.html
 * Le bouton "Authorize" permet de coller un jeton Keycloak pour tester.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "panier-service", version = "1.0",
                description = "MS1 · panier-service · Panier du client"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
