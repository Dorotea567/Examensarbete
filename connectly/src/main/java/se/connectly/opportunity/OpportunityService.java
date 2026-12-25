package se.connectly.opportunity;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.connectly.profile.Profile;
import se.connectly.profile.ProfileService;


import org.springframework.security.access.AccessDeniedException;

import java.util.List;

@Service
public class OpportunityService {

    private final OpportunityRepository opportunities;

    private final ProfileService profileService;

    public OpportunityService(OpportunityRepository opportunities, ProfileService profileService) {
        this.opportunities = opportunities;
        this.profileService = profileService;
    }

    @Transactional
    public Opportunity create (String keycloakId, OpportunityForm form) {
        Profile profile = profileService.getOrCreateMyProfile(keycloakId);

        if (!profile.isCompany()) {
            throw new AccessDeniedException("Bara företag kan skapa uppdrag");
        }

        Opportunity opportunity = new Opportunity(
                profile.getId(),
                form.compensation(),
                form.deadline(),
                form.description(),
                form.location(),
                form.title()
        );

        return opportunities.save(opportunity);
    }

    @Transactional
    public List<Opportunity> findMine(String keycloakId) {
        Profile profile = profileService.getOrCreateMyProfile(keycloakId);
        return opportunities.findByCompanyProfileIdOrderByCreatedAtDesc(profile.getId());
    }

}
