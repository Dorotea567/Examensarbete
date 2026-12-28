package se.connectly.opportunity;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import org.springframework.test.web.servlet.MockMvc;

import se.connectly.TestcontainersConfiguration;
import se.connectly.profile.Profile;
import se.connectly.profile.ProfileService;
import se.connectly.user.UserService;

/** Testar den publika tavlan. Alla anrop görs utan inloggning. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OpportunityBoardTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserService userService;

    @Autowired
    ProfileService profileService;

    @Autowired
    OpportunityRepository opportunities;

    private Profile newCompany(String name) {
        String keycloakId = "kc-" + UUID.randomUUID();
        userService.syncFromKeycloak(keycloakId, keycloakId + "@example.com", name, List.of("ROLE_COMPANY"));
        return profileService.getOrCreateMyProfile(keycloakId);
    }

    /** Sparar direkt i databasen, så att vi också kan testa en deadline som har passerat. */
    private Opportunity save(Profile company, String title, LocalDate deadline) {
        return opportunities.save(new Opportunity(
                company.getId(), "5 000 kr", deadline, "Beskrivning av uppdraget", "Malmö", title));
    }

    @Test
    void boardShowsOpportunityWithCompanyNameAndLinks() throws Exception {
        Profile company = newCompany("Tavelbolaget");
        Opportunity saved = save(company, "Synligt uppdrag", LocalDate.now().plusDays(7));

        mvc.perform(get("/opportunities"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Synligt uppdrag")))
                .andExpect(content().string(containsString("Tavelbolaget")))
                .andExpect(content().string(containsString("/p/" + company.getSlug())))
                .andExpect(content().string(containsString("/opportunities/" + saved.getId())));
    }

    @Test
    void boardHidesOpportunitiesWithPassedDeadline() throws Exception {
        Profile company = newCompany("Datumbolaget");
        save(company, "Gick ut igår", LocalDate.now().minusDays(1));
        save(company, "Sista dagen är idag", LocalDate.now());
        save(company, "Utan slutdatum", null);

        mvc.perform(get("/opportunities"))
                .andExpect(content().string(not(containsString("Gick ut igår"))))
                .andExpect(content().string(containsString("Sista dagen är idag")))
                .andExpect(content().string(containsString("Utan slutdatum")));
    }

    @Test
    void detailPageIsPublic() throws Exception {
        Opportunity saved = save(newCompany("Detaljbolaget"), "Hela uppdraget", null);

        mvc.perform(get("/opportunities/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("opportunity/detail"))
                .andExpect(content().string(containsString("Hela uppdraget")))
                .andExpect(content().string(containsString("Detaljbolaget")));
    }

    @Test
    void unknownOpportunityGives404() throws Exception {
        mvc.perform(get("/opportunities/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }

    @Test
    void newAndMineStillRequireLogin() throws Exception {
        mvc.perform(get("/opportunities/new")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/opportunities/mine")).andExpect(status().is3xxRedirection());
    }
    
}
