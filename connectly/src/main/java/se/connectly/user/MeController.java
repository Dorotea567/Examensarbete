package se.connectly.user;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Exempel på en skyddad REST-endpoint: GET /api/v1/me med en Bearer-token från Keycloak. */
@RestController
@RequestMapping("/api/v1/me")
class MeController {

    record MeResponse(String username, String email, List<String> roles) {
    }

    @GetMapping
    MeResponse me(@AuthenticationPrincipal Jwt jwt, JwtAuthenticationToken auth) {
        return new MeResponse(
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("email"),
                auth.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(a -> a.startsWith("ROLE_"))
                        .toList());
    }
}
