package se.connectly.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.OidcLoginRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;

import se.connectly.TestcontainersConfiguration;
import se.connectly.user.UserService;

/**
 * Integrationstester för profiler: riktig Postgres (Testcontainers), riktig säkerhet och riktiga mallar.
 * Varje test använder ett eget, slumpat Keycloak-id så att testerna inte påverkar varandra.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProfileTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserService userService;

    @Autowired
    ProfileService profileService;

    @Autowired
    ProfileRepository profiles;

    /** Skapar en användare i app_user (som vid inloggning) och returnerar dess Keycloak-id. */
    private String newUser(String name, String role) {
        String keycloakId = "kc-" + UUID.randomUUID();
        userService.syncFromKeycloak(keycloakId, keycloakId + "@example.com", name, List.of("ROLE_" + role));
        return keycloakId;
    }

    /** Låtsas att användaren är inloggad via Keycloak. */
    private OidcLoginRequestPostProcessor loggedIn(String keycloakId) {
        return oidcLogin().idToken(token -> token.subject(keycloakId));
    }

    // ---------- ProfileService ----------

    @Test
    void profileIsCreatedOnceWithSlugFromName() {
        String kc = newUser("Åsa Öberg", "CREATOR");

        Profile first = profileService.getOrCreateMyProfile(kc);
        Profile second = profileService.getOrCreateMyProfile(kc);

        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(first.getSlug()).startsWith("asa-oberg");
        assertThat(first.isCompany()).isFalse();
    }

    @Test
    void sameNameGetsUniqueSlug() {
        Profile a = profileService.getOrCreateMyProfile(newUser("Kim Testsson", "CREATOR"));
        Profile b = profileService.getOrCreateMyProfile(newUser("Kim Testsson", "CREATOR"));

        assertThat(b.getSlug()).isNotEqualTo(a.getSlug());
        assertThat(b.getSlug()).startsWith(a.getSlug() + "-");
    }

    @Test
    void userWithoutNameGetsFallback() {
        Profile profile = profileService.getOrCreateMyProfile(newUser(null, "CREATOR"));

        assertThat(profile.getDisplayName()).isEqualTo("Ny kreatör");
        assertThat(profile.getSlug()).startsWith("ny-kreator");
    }

    @Test
    void companyRoleGivesCompanyProfile() {
        Profile profile = profileService.getOrCreateMyProfile(newUser("Bolaget AB", "COMPANY"));

        assertThat(profile.isCompany()).isTrue();
    }

    // ---------- Webbsidor och säkerhet ----------

    @Test
    void myProfileRequiresLogin() throws Exception {
        mvc.perform(get("/profile/me")).andExpect(status().is3xxRedirection());
    }

    @Test
    void creatorSeesCreatorPage() throws Exception {
        String kc = newUser("Kreatör Ett", "CREATOR");

        mvc.perform(get("/profile/me").with(loggedIn(kc)))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/me"));
    }

    @Test
    void companySeesCompanyPage() throws Exception {
        String kc = newUser("Företag Ett", "COMPANY");

        mvc.perform(get("/profile/me").with(loggedIn(kc)))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/company/company-me"));
    }

    @Test
    void editSavesAndRedirects() throws Exception {
        String kc = newUser("Redigera Mig", "CREATOR");

        mvc.perform(post("/profile/me/edit").with(loggedIn(kc)).with(csrf())
                        .param("displayName", "Nytt Namn")
                        .param("bio", "Jag gör reels")
                        .param("instagramHandle", "  nyttnamn  "))
                .andExpect(redirectedUrl("/profile/me"));

        Profile saved = profileService.getOrCreateMyProfile(kc);
        assertThat(saved.getDisplayName()).isEqualTo("Nytt Namn");
        assertThat(saved.getBio()).isEqualTo("Jag gör reels");
        assertThat(saved.getInstagramHandle()).isEqualTo("nyttnamn");   // mellanslag borttrimmade
        assertThat(saved.getNiche()).isNull();                         // tomt fält blir null
    }

    @Test
    void emptyNameShowsValidationError() throws Exception {
        String kc = newUser("Tomt Namn", "CREATOR");

        mvc.perform(post("/profile/me/edit").with(loggedIn(kc)).with(csrf())
                        .param("displayName", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/edit"))
                .andExpect(model().attributeHasFieldErrors("form", "displayName"));
    }

    @Test
    void httpImageIsRejected() throws Exception {
        String kc = newUser("Bild Test", "CREATOR");

        mvc.perform(post("/profile/me/edit").with(loggedIn(kc)).with(csrf())
                        .param("displayName", "Bild Test")
                        .param("avatarUrl", "http://example.com/bild.jpg"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "avatarUrl"));
    }

    @Test
    void editWithoutCsrfIsForbidden() throws Exception {
        String kc = newUser("Csrf Test", "CREATOR");

        mvc.perform(post("/profile/me/edit").with(loggedIn(kc))
                        .param("displayName", "Hackad"))
                .andExpect(status().isForbidden());
    }

    @Test
    void creatorCannotSaveCompanyFields() throws Exception {
        String kc = newUser("Smart Kreatör", "CREATOR");

        mvc.perform(post("/profile/me/edit").with(loggedIn(kc)).with(csrf())
                        .param("displayName", "Smart Kreatör")
                        .param("companyName", "Fejkbolaget"))
                .andExpect(redirectedUrl("/profile/me"));

        assertThat(profileService.getOrCreateMyProfile(kc).getCompanyName()).isNull();
    }

    @Test
    void publicProfileWorksWithoutLogin() throws Exception {
        Profile profile = profileService.getOrCreateMyProfile(newUser("Publik Person", "CREATOR"));

        mvc.perform(get("/p/" + profile.getSlug()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/public"));
    }

    @Test
    void publicCompanyProfileUsesCompanyPage() throws Exception {
        Profile profile = profileService.getOrCreateMyProfile(newUser("Publikt Bolag", "COMPANY"));

        mvc.perform(get("/p/" + profile.getSlug()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/company/company-public"));
    }

    @Test
    void unknownSlugGives404() throws Exception {
        mvc.perform(get("/p/finns-inte-" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void workImagesAreSavedAndShownOnPublicPage() throws Exception {
        String kc = newUser("Stolt Kreatör", "CREATOR");

        mvc.perform(post("/profile/me/edit").with(loggedIn(kc)).with(csrf())
                        .param("displayName", "Stolt Kreatör")
                        .param("coverUrl", "https://example.com/stor.jpg")
                        .param("work2Url", "https://example.com/tva.jpg"))
                .andExpect(status().is3xxRedirection());

        Profile saved = profileService.getOrCreateMyProfile(kc);
        assertThat(saved.getWorks()).containsExactly("https://example.com/tva.jpg");

        mvc.perform(get("/p/" + saved.getSlug()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("https://example.com/stor.jpg")))
                .andExpect(content().string(containsString("https://example.com/tva.jpg")));
    }

    @Test
    void httpWorkImageIsRejected() throws Exception {
        String kc = newUser("Osäker Bild", "CREATOR");

        mvc.perform(post("/profile/me/edit").with(loggedIn(kc)).with(csrf())
                        .param("displayName", "Osäker Bild")
                        .param("work1Url", "http://example.com/bild.jpg"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "work1Url"));
    }
}
