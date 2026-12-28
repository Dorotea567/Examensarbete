package se.connectly.opportunity.application;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "opportunity_application")
public class OpportunityApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "opportunity_id", nullable = false)
    private UUID opportunityId;

    @Column(name = "creator_profile_id", nullable = false)
    private UUID creatorProfileId;

    @Column(nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected OpportunityApplication() {
    }

    public OpportunityApplication(UUID opportunityId, UUID creatorProfileId, String message) {
        this.opportunityId = opportunityId;
        this.creatorProfileId = creatorProfileId;
        this.message = message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getCreatorProfileId() {
        return creatorProfileId;
    }

    public UUID getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public UUID getOpportunityId() {
        return opportunityId;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void accept() {
        requirePending();
        status = ApplicationStatus.ACCEPTED;
    }

    public void reject(){
        requirePending();
        status = ApplicationStatus.REJECTED;
    }
    
    private void requirePending() {
        if (status != ApplicationStatus.PENDING) {
            throw new IllegalStateException("Ansökan är redan besvarad");
        }
    }
}