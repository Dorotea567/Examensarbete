package se.connectly.opportunity.application;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import se.connectly.opportunity.Opportunity;
import se.connectly.opportunity.OpportunityService;

import java.util.List;
import java.util.UUID;

@Controller
class OpportunityApplicationController {

    private final OpportunityService opportunityService;
    private final OpportunityApplicationService applicationService;

    OpportunityApplicationController(OpportunityService opportunityService,
                                     OpportunityApplicationService applicationService) {
        this.opportunityService = opportunityService;
        this.applicationService = applicationService;
    }

    @GetMapping("/opportunities/{id}/applications")
    @PreAuthorize("hasRole('COMPANY')")
    String applications(@PathVariable UUID id, @AuthenticationPrincipal OidcUser user, Model model) {
        Opportunity opportunity = findMyOpportunity(id, user);
        List<OpportunityApplication> applications = applicationService.findForOpportunity(opportunity);

        model.addAttribute("opportunity", opportunity);
        model.addAttribute("applications", applications);
        model.addAttribute("creators", applicationService.findCreators(applications));
        return "opportunity/applications";
    }

    @PostMapping("/opportunities/{id}/applications/{applicationId}/accept")
    @PreAuthorize("hasRole('COMPANY')")
    String accept(@PathVariable UUID id, @PathVariable UUID applicationId, @AuthenticationPrincipal OidcUser user) {
        applicationService.accept(findMyOpportunity(id, user), applicationId);
        return "redirect:/opportunities/" + id + "/applications";
    }

    @PostMapping("/opportunities/{id}/applications/{applicationId}/reject")
    @PreAuthorize("hasRole('COMPANY')")
    String reject(@PathVariable UUID id, @PathVariable UUID applicationId, @AuthenticationPrincipal OidcUser user) {
        applicationService.reject(findMyOpportunity(id, user), applicationId);
        return "redirect:/opportunities/" + id + "/applications";
    }


    @ExceptionHandler(IllegalStateException.class)
    String alreadyAnswered() {
        return "redirect:/opportunities/mine";
    }


    private Opportunity findMyOpportunity(UUID id, OidcUser user) {
        Opportunity opportunity = opportunityService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        opportunityService.requireOwner(user.getSubject(), opportunity);
        return opportunity;
    }
}