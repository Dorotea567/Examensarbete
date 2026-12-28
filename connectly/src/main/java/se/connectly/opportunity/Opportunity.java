package se.connectly.opportunity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "opportunity")
public class Opportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "company_profile_id", nullable = false)
    private UUID companyProfileId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    private String location;

    private String compensation;

    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OpportunityStatus status =
            OpportunityStatus.OPEN;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();


    protected Opportunity() {
    }

    public Opportunity(UUID companyProfileId, String compensation, LocalDate deadline, String description, String location, String title) {
        this.companyProfileId = companyProfileId;
        this.compensation = compensation;
        this.deadline = deadline;
        this.description = description;
        this.location = location;
        this.title = title;
    }

    public UUID getCompanyProfileId() {
        return companyProfileId;
    }

    public String getCompensation() {
        return compensation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public String getDescription() {
        return description;
    }

    public UUID getId() {
        return id;
    }

    public String getLocation() {
        return location;
    }

    public OpportunityStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    public boolean isExpired() {
        return deadline != null && deadline.isBefore(LocalDate.now());
    }

    public boolean isOpen() {
        return status == OpportunityStatus.OPEN && !isExpired();
    }
}
