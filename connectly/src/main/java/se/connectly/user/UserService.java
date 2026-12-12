package se.connectly.user;

import java.util.Collection;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Modulens publika API. Andra moduler ska använda den här klassen – aldrig AppUserRepository direkt.
 */
@Service
public class UserService {

    private final AppUserRepository users;

    UserService(AppUserRepository users) {
        this.users = users;
    }

    /** Skapar eller uppdaterar användaren efter inloggning via Keycloak. */
    @Transactional
    public AppUser syncFromKeycloak(String keycloakId, String email, String displayName, Collection<String> roles) {
        Role role = pickRole(roles);
        AppUser user = users.findByKeycloakId(keycloakId)
                .orElseGet(() -> new AppUser(keycloakId, email, displayName, role));
        user.update(email, displayName, role);
        return users.save(user);
    }

    @Transactional(readOnly = true)
    public Optional<AppUser> findByKeycloakId(String keycloakId) {
        return users.findByKeycloakId(keycloakId);
    }

    /** Om en användare har flera roller vinner ADMIN, sedan COMPANY. Standard är CREATOR. */
    static Role pickRole(Collection<String> roles) {
        if (roles.contains("ROLE_ADMIN") || roles.contains("ADMIN")) return Role.ADMIN;
        if (roles.contains("ROLE_COMPANY") || roles.contains("COMPANY")) return Role.COMPANY;
        return Role.CREATOR;
    }
}
