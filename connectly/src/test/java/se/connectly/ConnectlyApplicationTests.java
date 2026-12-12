package se.connectly;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import se.connectly.user.Role;
import se.connectly.user.UserService;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ConnectlyApplicationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserService userService;

    @Test
    void startpageIsPublic() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void adminRequiresLogin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }

    @Test
    void adminIsForbiddenForCreators() throws Exception {
        mvc.perform(get("/admin").with(oidcLogin().authorities(new SimpleGrantedAuthority("ROLE_CREATOR"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminWorksForAdmins() throws Exception {
        mvc.perform(get("/admin").with(oidcLogin().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }

    @Test
    void apiRequiresToken() throws Exception {
        mvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void apiReturnsCurrentUser() throws Exception {
        mvc.perform(get("/api/v1/me").with(jwt()
                        .jwt(j -> j.claim("preferred_username", "kreator").claim("email", "kreator@example.com"))
                        .authorities(new SimpleGrantedAuthority("ROLE_CREATOR"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("kreator"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_CREATOR"));
    }

    @Test
    void userIsSavedAndUpdatedAfterLogin() {
        var created = userService.syncFromKeycloak("kc-123", "a@example.com", "Anna", List.of("ROLE_CREATOR"));
        var updated = userService.syncFromKeycloak("kc-123", "a@example.com", "Anna", List.of("ROLE_COMPANY"));

        assertThat(updated.getId()).isEqualTo(created.getId());
        assertThat(updated.getRole()).isEqualTo(Role.COMPANY);
    }
}
