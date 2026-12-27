package se.connectly.opportunity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.OidcLoginRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;

import se.connectly.TestcontainersConfiguration;
import se.connectly.user.UserService;

/** Testar sidorna för uppdrag: behörighet, validering och att rätt saker sparas och visas. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OpportunityWebTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserService userService;

    @Autowired
    OpportunityService service;

    private String newUser(String role) {
        String keycloakId = "kc-" + UUID.randomUUID();
        userService.syncFromKeycloak(keycloakId, keycloakId + "@example.com", "Test", List.of("ROLE_" + role));
        return keycloakId;
    }

    /** Låtsas att användaren är inloggad via Keycloak med en viss roll. */
    private OidcLoginRequestPostProcessor loggedIn(String keycloakId, String role) {
        return oidcLogin()
                .idToken(token -> token.subject(keycloakId))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    // ---------- Behörighet ----------

    @Test
    void formRequiresLogin() throws Exception {
        mvc.perform(get("/opportunities/new")).andExpect(status().is3xxRedirection());
    }

    @Test
    void companySeesForm() throws Exception {
        mvc.perform(get("/opportunities/new").with(loggedIn(newUser("COMPANY"), "COMPANY")))
                .andExpect(status().isOk())
                .andExpect(view().name("opportunity/new"));
    }

    @Test
    void creatorIsForbidden() throws Exception {
        String creator = newUser("CREATOR");

        mvc.perform(get("/opportunities/new").with(loggedIn(creator, "CREATOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/opportunities/mine").with(loggedIn(creator, "CREATOR")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/opportunities/new").with(loggedIn(creator, "CREATOR")).with(csrf())
                        .param("title", "Otillåtet")
                        .param("description", "Text"))
                .andExpect(status().isForbidden());
    }

    // ---------- Spara ----------

    @Test
    void validFormIsSavedAndShownOnMyPage() throws Exception {
        String company = newUser("COMPANY");

        mvc.perform(post("/opportunities/new").with(loggedIn(company, "COMPANY")).with(csrf())
                        .param("title", "  Sommarkampanj  ")
                        .param("description", "Vi söker en kreatör")
                        .param("location", "")
                        .param("deadline", LocalDate.now().plusDays(7).toString()))
                .andExpect(redirectedUrl("/opportunities/mine"));

        List<Opportunity> mine = service.findMine(company);
        assertThat(mine).hasSize(1);
        assertThat(mine.getFirst().getTitle()).isEqualTo("Sommarkampanj");
        assertThat(mine.getFirst().getLocation()).isNull();

        mvc.perform(get("/opportunities/mine").with(loggedIn(company, "COMPANY")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sommarkampanj")));
    }

    @Test
    void invalidFormIsShownAgainAndNotSaved() throws Exception {
        String company = newUser("COMPANY");

        mvc.perform(post("/opportunities/new").with(loggedIn(company, "COMPANY")).with(csrf())
                        .param("title", " ")
                        .param("description", "Text")
                        .param("deadline", LocalDate.now().minusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("opportunity/new"))
                .andExpect(model().attributeHasFieldErrors("form", "title", "deadline"));

        assertThat(service.findMine(company)).isEmpty();
    }

    // ---------- Meny ----------

    @Test
    void onlyCompaniesSeeMyOpportunitiesLink() throws Exception {
        mvc.perform(get("/").with(loggedIn(newUser("COMPANY"), "COMPANY")))
                .andExpect(content().string(containsString("Mina uppdrag")));
        mvc.perform(get("/").with(loggedIn(newUser("CREATOR"), "CREATOR")))
                .andExpect(content().string(not(containsString("Mina uppdrag"))));
    }
}
