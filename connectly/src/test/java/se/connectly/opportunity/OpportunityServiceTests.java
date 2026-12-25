package se.connectly.opportunity;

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
import se.connectly.profile.ProfileService;
import se.connectly.user.UserService;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class OpportunityServiceTests {

    @Autowired
    UserService userService;

    @Autowired
    ProfileService profileService;

    @Autowired
    OpportunityService service;

    private String newUser(String name, String role) {
        String keycloakId = "kc-" + UUID.randomUUID();
        userService.syncFromKeycloak(keycloakId, keycloakId + "@example.com", name, List.of("ROLE_" + role));
        return keycloakId;
    }

    private OpportunityForm form(String title) {
        return new OpportunityForm(title, "Vi söker en kreatör.", "Stockholm", "5 000 kr",
                LocalDate.now().plusDays(14));
    }

    @Test
    void companyCanCreateOpportunity() {
        String company = newUser("Bolaget AB", "COMPANY");
        LocalDate deadline = LocalDate.now().plusDays(14);

        Opportunity saved = service.create(company, form("Sommarkampanj"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCompanyProfileId())
                .isEqualTo(profileService.getOrCreateMyProfile(company).getId());
        assertThat(saved.getTitle()).isEqualTo("Sommarkampanj");
        assertThat(saved.getDescription()).isEqualTo("Vi söker en kreatör.");
        assertThat(saved.getLocation()).isEqualTo("Stockholm");
        assertThat(saved.getCompensation()).isEqualTo("5 000 kr");
        assertThat(saved.getDeadline()).isEqualTo(deadline);
        assertThat(saved.getStatus()).isEqualTo(OpportunityStatus.OPEN);
    }

    @Test
    void creatorCannotCreateOpportunity() {
        String creator = newUser("Kreatör Ett", "CREATOR");

        assertThatThrownBy(() -> service.create(creator, form("Får inte skapas")))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(service.findMine(creator)).isEmpty();
    }

    @Test
    void findMineOnlyReturnsOwnOpportunitiesNewestFirst() {
        String first = newUser("Företag Ett", "COMPANY");
        String second = newUser("Företag Två", "COMPANY");

        service.create(first, form("Äldst"));
        service.create(first, form("Nyast"));
        service.create(second, form("Någon annans"));

        assertThat(service.findMine(first))
                .extracting(Opportunity::getTitle)
                .containsExactly("Nyast", "Äldst");
    }
}
