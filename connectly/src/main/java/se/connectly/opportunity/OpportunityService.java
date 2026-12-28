package se.connectly.opportunity;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.connectly.opportunity.application.OpportunityApplication;
import se.connectly.profile.Profile;
import se.connectly.profile.ProfileService;


import org.springframework.security.access.AccessDeniedException;

import java.util.*;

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

    @Transactional(readOnly = true)
    public List<Opportunity> findOpen() {
        return opportunities.findByStatusOrderByCreatedAtDesc(OpportunityStatus.OPEN).stream()
                .filter(opportunity -> !opportunity.isExpired())
                .toList();
    }


    @Transactional
    public List<Opportunity> findMine(String keycloakId) {
        Profile profile = profileService.getOrCreateMyProfile(keycloakId);
        return opportunities.findByCompanyProfileIdOrderByCreatedAtDesc(profile.getId());
    }

    @Transactional(readOnly = true)
    public Map<UUID, Profile> findCompanies(List<Opportunity> list) {
        List<UUID> ids = list.stream()
                .map(Opportunity::getCompanyProfileId)
                .distinct()
                .toList();

        Map<UUID, Profile> companies = new HashMap<>();
        for (Profile company : profileService.findByIds(ids)) {
            companies.put(company.getId(), company);
        }
        return companies;
    }

    @Transactional(readOnly = true)
    public Optional<Opportunity> findById(UUID id) {
        return opportunities.findById(id);
    }

    @Transactional(readOnly = true)
    public Profile findCompany(Opportunity opportunity) {
        return findCompanies(List.of(opportunity)).get(opportunity.getCompanyProfileId());
    }

    @Transactional(readOnly = true)
    public Map<UUID, Opportunity> findOpportunities(List<OpportunityApplication> applications) {
        List<UUID> ids = applications.stream()
                .map(OpportunityApplication::getOpportunityId)
                .toList();

        Map<UUID, Opportunity> result = new HashMap<>();
        for (Opportunity opportunity : opportunities.findAllById(ids)) {
            result.put(opportunity.getId(), opportunity);
        }
        return result;
    }
    @Transactional
    public void requireOwner(String keycloakId, Opportunity opportunity) {
        Profile profile= profileService.getOrCreateMyProfile(keycloakId);

        if (!opportunity.getCompanyProfileId().equals(profile.getId())) {
            throw new AccessDeniedException("Det här är inte ditt uppdrag");
        }
    }


}
