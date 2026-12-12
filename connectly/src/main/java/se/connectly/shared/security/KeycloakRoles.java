package se.connectly.shared.security;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

/**
 * Keycloak lägger användarens realm-roller i claimet "roles" (se protocol mapper i keycloak/connectly-realm.json).
 * Här görs de om till Spring Security-roller: CREATOR -> ROLE_CREATOR.
 */
public final class KeycloakRoles {

    public static final String CLAIM = "roles";

    private KeycloakRoles() {
    }

    public static List<GrantedAuthority> fromClaims(Map<String, Object> claims) {
        if (!(claims.get(CLAIM) instanceof Collection<?> roles)) {
            return List.of();
        }
        return roles.stream()
                .map(Object::toString)
                .filter(role -> role.equals(role.toUpperCase()))   // hoppa över Keycloaks egna, t.ex. offline_access
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }

    public static Converter<Jwt, AbstractAuthenticationToken> jwtConverter() {
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> fromClaims(jwt.getClaims()));
        converter.setPrincipalClaimName("preferred_username");
        return converter;
    }
}
