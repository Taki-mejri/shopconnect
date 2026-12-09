package tn.esprit.shopconnect.livraison.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Keycloak place les rôles du realm dans le jeton sous "realm_access.roles".
 * Spring Security ne les lit pas tout seul : on les transforme en
 * ROLE_CLIENT, ROLE_VENDEUR, ROLE_ADMIN pour pouvoir écrire hasRole('VENDEUR').
 */
@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> roles = new ArrayList<>();

        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof List<?> listeRoles) {
            for (Object role : listeRoles) {
                roles.add(new SimpleGrantedAuthority("ROLE_" + role));
            }
        }

        String nomUtilisateur = jwt.getClaimAsString("preferred_username");
        return new JwtAuthenticationToken(jwt, roles, nomUtilisateur);
    }
}
