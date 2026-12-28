package se.connectly.home;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import se.connectly.profile.ProfileService;

@Controller
class HomeController {

    private final ProfileService profileService;

    HomeController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/")
    String home(@AuthenticationPrincipal OidcUser user, Model model) {
        if (user != null) {
            String namn = user.getGivenName() != null
                    ? user.getGivenName()
                    : user.getPreferredUsername();           
            model.addAttribute("namn", namn);
        }
        model.addAttribute("companies", profileService.findCompaniesWithName());
        return "index";
    }
}
