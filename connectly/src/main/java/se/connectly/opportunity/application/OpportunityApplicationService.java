package se.connectly.opportunity.application;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.connectly.opportunity.Opportunity;
import se.connectly.profile.Profile;
import se.connectly.profile.ProfileService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OpportunityApplicationService {

    private final OpportunityApplicationRepository applications;
    private final ProfileService profileService;

    OpportunityApplicationService(OpportunityApplicationRepository applications, ProfileService profileService) {
        this.applications = applications;
        this.profileService = profileService;
    }

    @Transactional
    public OpportunityApplication apply(String keycloakId, Opportunity opportunity, String message) {
        Profile profile = profileService.getOrCreateMyProfile(keycloakId);

        if (profile.isCompany()) {
            throw new AccessDeniedException("Bara kreatörer kan ansöka om uppdrag");
        }

        if (!opportunity.isOpen()){
            throw new IllegalStateException("Uppdraget är stängt");
        }

        if (applications.existsByOpportunityIdAndCreatorProfileId(opportunity.getId(), profile.getId())) {
            throw new IllegalStateException("Du har redan ansökt");
        }

        OpportunityApplication application =
                new OpportunityApplication(opportunity.getId(), profile.getId(), message);

        return applications.save(application);
    }

    @Transactional
    public boolean hasApplied(String keycloakId, Opportunity opportunity) {
        Profile profile = profileService.getOrCreateMyProfile(keycloakId);
        return applications.existsByOpportunityIdAndCreatorProfileId(opportunity.getId(), profile.getId());
    }
    @Transactional
    public List<OpportunityApplication> findMine(String keycloakId) {
        Profile profile = profileService.getOrCreateMyProfile(keycloakId);
        return applications.findByCreatorProfileIdOrderByCreatedAtDesc(profile.getId());
    }

    @Transactional(readOnly = true)
    public List<OpportunityApplication> findForOpportunity(Opportunity opportunity) {
        return applications.findByOpportunityIdOrderByCreatedAtDesc(opportunity.getId());
    }

    @Transactional(readOnly = true)
    public Map<UUID, Profile> findCreators(List<OpportunityApplication> list) {
        List<UUID> ids = list.stream()
                .map(OpportunityApplication::getCreatorProfileId)
                .toList();

        Map<UUID, Profile> creators = new HashMap<>();
        for (Profile creator : profileService.findByIds(ids)) {
            creators.put(creator.getId(), creator);
        }
        return creators;
    }

    @Transactional
    public void accept(Opportunity opportunity, UUID applicationId) {
        findApplication(opportunity, applicationId).accept();
    }

    @Transactional
    public void reject(Opportunity opportunity, UUID applicationId){
        findApplication(opportunity, applicationId).reject();
    }

    private OpportunityApplication findApplication(Opportunity opportunity, UUID applicationId) {
        return applications.findByIdAndOpportunityId(applicationId, opportunity.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}