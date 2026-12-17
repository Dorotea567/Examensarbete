package se.connectly.profile;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class ProfileController {

    private final ProfileService service;

    public ProfileController(ProfileService service) {
        this.service = service;
    }

    @GetMapping("/profile/me")
    String profile (@AuthenticationPrincipal OidcUser user, Model model){
        Profile profile = service.getOrCreateMyProfile(user.getSubject());
        model.addAttribute("profile", profile);
        return "profile/me";
    }


}
