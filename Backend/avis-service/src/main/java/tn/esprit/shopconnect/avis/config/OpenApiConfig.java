package tn.esprit.shopconnect.avis.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/**
 * Documentation Swagger : http://localhost:8087/swagger-ui.html
 * Le bouton "Authorize" permet de coller un jeton Keycloak pour tester.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "avis-service", version = "1.0",
                description = "MS7 · avis-service · Avis et réponses (temps réel via WebSocket)"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
