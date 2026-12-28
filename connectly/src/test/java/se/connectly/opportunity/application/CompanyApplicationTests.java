package se.connectly.opportunity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import se.connectly.opportunity.OpportunityForm;
import se.connectly.opportunity.OpportunityService;
import se.connectly.user.UserService;

/** Testar att företaget kan se och svara på ansökningar, men bara på sina egna uppdrag. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CompanyApplicationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserService userService;

    @Autowired
    OpportunityService opportunityService;

    @Autowired
    OpportunityApplicationService applicationService;

    private String newUser(String name, String role) {
        String keycloakId = "kc-" + UUID.randomUUID();
        userService.syncFromKeycloak(keycloakId, keycloakId + "@example.com", name, List.of("ROLE_" + role));
        return keycloakId;
    }

    private Opportunity newOpportunity(String company) {
        return opportunityService.create(company, new OpportunityForm("Uppdrag", "Beskrivning", null, null, null));
    }

    private OidcLoginRequestPostProcessor loggedIn(String keycloakId, String role) {
        return oidcLogin()
                .idToken(token -> token.subject(keycloakId))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test
    void ownerSeesApplications() throws Exception {
        String company = newUser("Bolaget", "COMPANY");
        Opportunity opportunity = newOpportunity(company);
        applicationService.apply(newUser("Kim Kreatör", "CREATOR"), opportunity, "Välj mig!");

        mvc.perform(get("/opportunities/" + opportunity.getId() + "/applications").with(loggedIn(company, "COMPANY")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kim Kreatör")))
                .andExpect(content().string(containsString("Välj mig!")));
    }

    @Test
    void othersCannotSeeApplications() throws Exception {
        String url = "/opportunities/" + newOpportunity(newUser("Bolaget", "COMPANY")).getId() + "/applications";

        mvc.perform(get(url).with(loggedIn(newUser("Annat bolag", "COMPANY"), "COMPANY")))
                .andExpect(status().isForbidden());
        mvc.perform(get(url).with(loggedIn(newUser("Kreatör", "CREATOR"), "CREATOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get(url)).andExpect(status().is3xxRedirection());
    }

    // ---------- Svara ----------

    private ApplicationStatus statusOf(String creator) {
        return applicationService.findMine(creator).getFirst().getStatus();
    }

    private String answerUrl(Opportunity opportunity, OpportunityApplication application, String answer) {
        return "/opportunities/" + opportunity.getId() + "/applications/" + application.getId() + "/" + answer;
    }

    @Test
    void ownerCanAcceptAndCreatorSeesAnswer() throws Exception {
        String company = newUser("Bolaget", "COMPANY");
        String creator = newUser("Kim", "CREATOR");
        Opportunity opportunity = newOpportunity(company);
        OpportunityApplication application = applicationService.apply(creator, opportunity, "Hej");

        mvc.perform(post(answerUrl(opportunity, application, "accept")).with(loggedIn(company, "COMPANY")).with(csrf()))
                .andExpect(redirectedUrl("/opportunities/" + opportunity.getId() + "/applications"));

        assertThat(statusOf(creator)).isEqualTo(ApplicationStatus.ACCEPTED);
        mvc.perform(get("/applications/mine").with(loggedIn(creator, "CREATOR")))
                .andExpect(content().string(containsString("Accepterad")));
    }

    @Test
    void ownerCanRejectButNotChangeTheAnswer() throws Exception {
        String company = newUser("Bolaget", "COMPANY");
        String creator = newUser("Kim", "CREATOR");
        Opportunity opportunity = newOpportunity(company);
        OpportunityApplication application = applicationService.apply(creator, opportunity, "Hej");

        mvc.perform(post(answerUrl(opportunity, application, "reject")).with(loggedIn(company, "COMPANY")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post(answerUrl(opportunity, application, "accept")).with(loggedIn(company, "COMPANY")).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(statusOf(creator)).isEqualTo(ApplicationStatus.REJECTED);
    }

    @Test
    void otherCompanyCannotAnswer() throws Exception {
        String other = newUser("Annat bolag", "COMPANY");
        String creator = newUser("Kim", "CREATOR");
        Opportunity opportunity = newOpportunity(newUser("Bolaget", "COMPANY"));
        OpportunityApplication application = applicationService.apply(creator, opportunity, "Hej");

        // Direkt på någon annans uppdrag
        mvc.perform(post(answerUrl(opportunity, application, "accept")).with(loggedIn(other, "COMPANY")).with(csrf()))
                .andExpect(status().isForbidden());
        // Eget uppdrag i adressen, men någon annans ansökan
        mvc.perform(post(answerUrl(newOpportunity(other), application, "accept")).with(loggedIn(other, "COMPANY")).with(csrf()))
                .andExpect(status().isNotFound());

        assertThat(statusOf(creator)).isEqualTo(ApplicationStatus.PENDING);
    }
}
