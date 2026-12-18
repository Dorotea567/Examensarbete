package se.connectly.profile;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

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

    @GetMapping("/profile/me/edit")
    String editForm(@AuthenticationPrincipal OidcUser user, Model model){
        Profile profile = service.getOrCreateMyProfile(user.getSubject());
        model.addAttribute("form", ProfileForm.from(profile));

        return "profile/edit";
    }

   @PostMapping("/profile/me/edit")
    String save(@AuthenticationPrincipal OidcUser user, @Valid @ModelAttribute("form") ProfileForm form, BindingResult result){
        if (result.hasErrors()){
            return "profile/edit";
        }
        service.updateMyProfile(user.getSubject(),form);
        return "redirect:/profile/me";
    }


}
