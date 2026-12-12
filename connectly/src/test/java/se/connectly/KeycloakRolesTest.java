package se.connectly;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import se.connectly.shared.security.KeycloakRoles;

/** Vanligt enhetstest – ingen Spring, ingen databas. */
class KeycloakRolesTest {

    @Test
    void mapsKeycloakRolesToSpringRoles() {
        var authorities = KeycloakRoles.fromClaims(Map.of("roles", List.of("CREATOR", "offline_access")));

        assertThat(authorities).extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_CREATOR");
    }

    @Test
    void handlesMissingClaim() {
        assertThat(KeycloakRoles.fromClaims(Map.of())).isEmpty();
    }
}
