package se.connectly.opportunity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;

import se.connectly.TestcontainersConfiguration;
import se.connectly.opportunity.Opportunity;
import se.connectly.opportunity.OpportunityRepository;
import se.connectly.profile.ProfileService;
import se.connectly.user.UserService;

/** Testar reglerna för vem som får ansöka och när. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class OpportunityApplicationServiceTests {

    @Autowired
    UserService userService;

    @Autowired
    ProfileService profileService;

    @Autowired
    OpportunityRepository opportunities;

    @Autowired
    OpportunityApplicationRepository applications;

    @Autowired
    OpportunityApplicationService service;

    private String newUser(String role) {
        String keycloakId = "kc-" + UUID.randomUUID();
        userService.syncFromKeycloak(keycloakId, keycloakId + "@example.com", "Test", List.of("ROLE_" + role));
        return keycloakId;
    }

    private Opportunity newOpportunity(LocalDate deadline) {
        UUID companyId = profileService.getOrCreateMyProfile(newUser("COMPANY")).getId();
        return opportunities.save(new Opportunity(companyId, null, deadline, "Beskrivning", null, "Uppdrag"));
    }

    @Test
    void creatorCanApply() {
        String creator = newUser("CREATOR");
        Opportunity opportunity = newOpportunity(null);

        OpportunityApplication saved = service.apply(creator, opportunity, "Jag är intresserad!");

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getOpportunityId()).isEqualTo(opportunity.getId());
        assertThat(saved.getCreatorProfileId())
                .isEqualTo(profileService.getOrCreateMyProfile(creator).getId());
        assertThat(saved.getMessage()).isEqualTo("Jag är intresserad!");
        assertThat(saved.getStatus()).isEqualTo(ApplicationStatus.PENDING);
    }

    @Test
    void companyCannotApply() {
        String company = newUser("COMPANY");
        Opportunity opportunity = newOpportunity(null);

        assertThatThrownBy(() -> service.apply(company, opportunity, "Hej"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void cannotApplyTwice() {
        String creator = newUser("CREATOR");
        Opportunity opportunity = newOpportunity(null);
        service.apply(creator, opportunity, "Första");

        assertThatThrownBy(() -> service.apply(creator, opportunity, "Andra"))
                .isInstanceOf(IllegalStateException.class);

        UUID creatorId = profileService.getOrCreateMyProfile(creator).getId();
        assertThat(applications.findByCreatorProfileIdOrderByCreatedAtDesc(creatorId)).hasSize(1);
    }

    @Test
    void cannotApplyAfterDeadline() {
        String creator = newUser("CREATOR");
        Opportunity expired = newOpportunity(LocalDate.now().minusDays(1));

        assertThatThrownBy(() -> service.apply(creator, expired, "För sent"))
                .isInstanceOf(IllegalStateException.class);
    }
}
