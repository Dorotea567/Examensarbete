package se.connectly.opportunity.application;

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
import se.connectly.opportunity.Opportunity;
import se.connectly.opportunity.OpportunityRepository;
import se.connectly.profile.ProfileService;
import se.connectly.user.UserService;

/** Testar ansökningsformuläret på uppdragets sida. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OpportunityApplicationWebTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserService userService;

    @Autowired
    ProfileService profileService;

    @Autowired
    OpportunityRepository opportunities;

    @Autowired
    OpportunityApplicationRepository applications;

    private String newUser(String role) {
        String keycloakId = "kc-" + UUID.randomUUID();
        userService.syncFromKeycloak(keycloakId, keycloakId + "@example.com", "Test", List.of("ROLE_" + role));
        return keycloakId;
    }

    private Opportunity newOpportunity(LocalDate deadline) {
        UUID companyId = profileService.getOrCreateMyProfile(newUser("COMPANY")).getId();
        return opportunities.save(new Opportunity(companyId, null, deadline, "Beskrivning", null, "Uppdrag"));
    }

    private List<OpportunityApplication> applicationsBy(String creator) {
        UUID creatorId = profileService.getOrCreateMyProfile(creator).getId();
        return applications.findByCreatorProfileIdOrderByCreatedAtDesc(creatorId);
    }

    private OidcLoginRequestPostProcessor loggedIn(String keycloakId, String role) {
        return oidcLogin()
                .idToken(token -> token.subject(keycloakId))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test
    void formIsOnlyShownToCreators() throws Exception {
        String url = "/opportunities/" + newOpportunity(null).getId();

        mvc.perform(get(url).with(loggedIn(newUser("CREATOR"), "CREATOR")))
                .andExpect(content().string(containsString("Skicka ansökan")));
        mvc.perform(get(url).with(loggedIn(newUser("COMPANY"), "COMPANY")))
                .andExpect(content().string(not(containsString("Skicka ansökan"))));
        mvc.perform(get(url))
                .andExpect(content().string(containsString("Logga in för att ansöka")));
    }

    @Test
    void creatorCanApplyOnceFromThePage() throws Exception {
        String creator = newUser("CREATOR");
        String url = "/opportunities/" + newOpportunity(null).getId();

        mvc.perform(post(url + "/apply").with(loggedIn(creator, "CREATOR")).with(csrf())
                        .param("message", "Jag vill gärna vara med"))
                .andExpect(redirectedUrl(url));

        mvc.perform(get(url).with(loggedIn(creator, "CREATOR")))
                .andExpect(content().string(containsString("Du har ansökt")))
                .andExpect(content().string(not(containsString("Skicka ansökan"))));

        mvc.perform(post(url + "/apply").with(loggedIn(creator, "CREATOR")).with(csrf())
                        .param("message", "En gång till"))
                .andExpect(status().isOk());

        assertThat(applicationsBy(creator)).hasSize(1);
    }

    @Test
    void emptyMessageIsNotSaved() throws Exception {
        String creator = newUser("CREATOR");

        mvc.perform(post("/opportunities/" + newOpportunity(null).getId() + "/apply")
                        .with(loggedIn(creator, "CREATOR")).with(csrf())
                        .param("message", "  "))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "message"));

        assertThat(applicationsBy(creator)).isEmpty();
    }

    @Test
    void companyIsForbiddenAndAnonymousMustLogIn() throws Exception {
        String url = "/opportunities/" + newOpportunity(null).getId() + "/apply";

        mvc.perform(post(url).with(loggedIn(newUser("COMPANY"), "COMPANY")).with(csrf()).param("message", "Hej"))
                .andExpect(status().isForbidden());
        mvc.perform(post(url).with(csrf()).param("message", "Hej"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void expiredOpportunityHasNoForm() throws Exception {
        String creator = newUser("CREATOR");
        String url = "/opportunities/" + newOpportunity(LocalDate.now().minusDays(1)).getId();

        mvc.perform(get(url).with(loggedIn(creator, "CREATOR")))
                .andExpect(content().string(containsString("stängt för ansökningar")))
                .andExpect(content().string(not(containsString("Skicka ansökan"))));
        mvc.perform(post(url + "/apply").with(loggedIn(creator, "CREATOR")).with(csrf()).param("message", "Sen"))
                .andExpect(status().isOk());

        assertThat(applicationsBy(creator)).isEmpty();
    }

    @Test
    void myApplicationsShowsOnlyOwnApplications() throws Exception {
        String creator = newUser("CREATOR");
        String other = newUser("CREATOR");
        String url = "/opportunities/" + newOpportunity(null).getId() + "/apply";
        mvc.perform(post(url).with(loggedIn(creator, "CREATOR")).with(csrf()).param("message", "Min egen text"));
        mvc.perform(post(url).with(loggedIn(other, "CREATOR")).with(csrf()).param("message", "Någon annans text"));

        mvc.perform(get("/applications/mine").with(loggedIn(creator, "CREATOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Min egen text")))
                .andExpect(content().string(containsString("Väntar på svar")))
                .andExpect(content().string(not(containsString("Någon annans text"))));
    }

    @Test
    void myApplicationsIsOnlyForCreators() throws Exception {
        mvc.perform(get("/applications/mine").with(loggedIn(newUser("COMPANY"), "COMPANY")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/applications/mine")).andExpect(status().is3xxRedirection());
    }
}
