package se.connectly.opportunity.application;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface OpportunityApplicationRepository extends JpaRepository<OpportunityApplication, UUID> {

    boolean existsByOpportunityIdAndCreatorProfileId(UUID opportunityId, UUID creatorProfileId);

    List<OpportunityApplication> findByCreatorProfileIdOrderByCreatedAtDesc(UUID creatorProfileId);
    List<OpportunityApplication> findByOpportunityIdOrderByCreatedAtDesc(UUID opportunityId);

    Optional<OpportunityApplication> findByIdAndOpportunityId(UUID id, UUID opportunityId);
}