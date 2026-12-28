package se.connectly.opportunity;

import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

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

    @GetMapping("/opportunities")
    String board(Model model){
        List<Opportunity> open = service.findOpen();
        model.addAttribute("opportunities", open);
        model.addAttribute("companies", service.findCompanies(open));

        return "opportunity/board";
    }
    @GetMapping("/opportunities/{id}")
    String detail(@PathVariable UUID id, Model model) {
        Opportunity opportunity = service.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("opportunity", opportunity);
        model.addAttribute("company", service.findCompany(opportunity));

        return "opportunity/detail";
    }

    @InitBinder
    void trimStrings(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }
}
