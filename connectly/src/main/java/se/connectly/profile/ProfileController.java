package se.connectly.profile;

import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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
        return profile.isCompany() ? "profile/company/company-me" : "profile/me";
    }

    @GetMapping("/profile/me/edit")
    String editForm(@AuthenticationPrincipal OidcUser user, Model model){
        Profile profile = service.getOrCreateMyProfile(user.getSubject());
        model.addAttribute("form", ProfileForm.from(profile));

        return editView(profile);
    }

   @PostMapping("/profile/me/edit")
    String save(@AuthenticationPrincipal OidcUser user, @Valid @ModelAttribute("form") ProfileForm form, BindingResult result){
        if (result.hasErrors()){
            return editView(service.getOrCreateMyProfile(user.getSubject()));
        }
        service.updateMyProfile(user.getSubject(),form);
        return "redirect:/profile/me";
    }

    @GetMapping("/p/{slug}")
    String publicProfile(@PathVariable String slug, Model model){
       Profile profile = service.findBySlug(slug)
               .orElseThrow(() ->
                       new ResponseStatusException(HttpStatus.NOT_FOUND));
       model.addAttribute("profile", profile);
       return profile.isCompany() ? "profile/company/company-public" : "profile/public";
    }

    private String editView(Profile profile){
        return profile.isCompany() ? "profile/company/company-edit": "profile/edit";
    }

    @InitBinder
    void trimStrings(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }


}
