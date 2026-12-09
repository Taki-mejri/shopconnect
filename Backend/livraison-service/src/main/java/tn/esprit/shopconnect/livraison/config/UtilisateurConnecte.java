package tn.esprit.shopconnect.livraison.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

/** Petites aides pour lire l'utilisateur connecté depuis son jeton. */
public final class UtilisateurConnecte {

    private UtilisateurConnecte() {
    }

    /** Identifiant Keycloak de l'utilisateur (claim "sub" du jeton). */
    public static String id(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        return jwt.getSubject();
    }

    public static boolean estAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
