package se.connectly.opportunity;

import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class OpportunityController {

    private final OpportunityService service;

    public OpportunityController(OpportunityService service) {
        this.service = service;
    }

    @GetMapping("/opportunities/new")
    @PreAuthorize("hasRole('COMPANY')")
    String newForm(Model model){
        model.addAttribute("form", new OpportunityForm(
                null, null, null, null, null
        ));
        return "opportunity/new";
    }

    @PostMapping("/opportunities/new")
    @PreAuthorize("hasRole('COMPANY')")
    String save(@AuthenticationPrincipal OidcUser user, @Valid @ModelAttribute("form") OpportunityForm form, BindingResult result){
        if (result.hasErrors()){
            return "opportunity/new";
        }
        service.create(user.getSubject(), form);

        return "redirect:/opportunities/mine";
    }

    @GetMapping("/opportunities/mine")
    @PreAuthorize("hasRole('COMPANY')")
    String mine(@AuthenticationPrincipal OidcUser user, Model model) {
        model.addAttribute("opportunities", service.findMine(user.getSubject()));
        return "opportunity/mine";
    }

    @InitBinder
    void trimStrings(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }
}
