package se.connectly.opportunity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface OpportunityRepository extends JpaRepository<Opportunity, UUID> {

    List<Opportunity> findByCompanyProfileIdOrderByCreatedAtDesc(UUID companyProfileId);

    List<Opportunity> findByStatusOrderByCreatedAtDesc(OpportunityStatus status);
    
}
