package se.connectly.opportunity;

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
import se.connectly.opportunity.application.ApplicationForm;
import se.connectly.opportunity.application.OpportunityApplication;
import se.connectly.opportunity.application.OpportunityApplicationService;

import java.util.List;
import java.util.UUID;

@Controller
public class OpportunityController {

    private final OpportunityService service;
    private final OpportunityApplicationService applicationService;

    public OpportunityController(OpportunityService service, OpportunityApplicationService applicationService) {
        this.service = service;
        this.applicationService = applicationService;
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
    String detail(@PathVariable UUID id, @AuthenticationPrincipal OidcUser user, Model model) {
        model.addAttribute("form", new ApplicationForm(null));
        return showDetail(findOr404(id), user, model);
    }

    @PostMapping("/opportunities/{id}/apply")
    @PreAuthorize("hasRole('CREATOR')")
    String apply(@PathVariable UUID id, @AuthenticationPrincipal OidcUser user,
                 @Valid @ModelAttribute("form") ApplicationForm form, BindingResult result, Model model) {
        Opportunity opportunity = findOr404(id);

        if (result.hasErrors()) {
           return showDetail(opportunity, user, model);
        }
        try {
            applicationService.apply(user.getSubject(), opportunity, form.message());
        } catch (IllegalStateException e) {
            return showDetail(opportunity, user, model);
        }
        return "redirect:/opportunities/" + id;
    }

    @GetMapping("/applications/mine")
    @PreAuthorize("hasRole('CREATOR')")
    String myApplications(@AuthenticationPrincipal OidcUser user, Model model) {
        List<OpportunityApplication> applications = applicationService.findMine(user.getSubject());
        model.addAttribute("applications", applications);
        model.addAttribute("opportunities", service.findOpportunities(applications));
        return "opportunity/my-applications";
    }

    private Opportunity findOr404(UUID id) {
        return service.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String showDetail(Opportunity opportunity, OidcUser user, Model model) {
        model.addAttribute("opportunity", opportunity);
        model.addAttribute("company", service.findCompany(opportunity));
        model.addAttribute("applied",
                user != null && applicationService.hasApplied(user.getSubject(), opportunity));
        return "opportunity/detail";
    }

    @InitBinder
    void trimStrings(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }
}
