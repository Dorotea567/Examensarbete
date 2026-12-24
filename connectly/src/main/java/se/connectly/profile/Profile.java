package se.connectly.profile;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name= "profile")
public class Profile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name= "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    private String bio;

    private String niche;

    @Column(name = "instagram_handle")
    private String instagramHandle;

    @Column(name = "avatar_url")
    private String avatarUrl;

    private String location;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Column(name = "company_name")
    private String companyName;

    private String website;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileType type;

   @PreUpdate
    private void onUpdate(){
        updatedAt = Instant.now();
    }

    protected Profile() {}

    public Profile(UUID userId, String slug, String displayName, ProfileType type) {
        this.userId = userId;
        this.slug = slug;
        this.displayName = displayName;
        this.type = type;
    }

    public ProfileType getType() {
        return type;
    }

    public String getSlug() {
        return slug;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getBio() {
        return bio;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getDisplayName() {
        return displayName;
    }

    public UUID getId() {
        return id;
    }

    public String getInstagramHandle() {
        return instagramHandle;
    }

    public String getLocation() {
        return location;
    }

    public String getNiche() {
        return niche;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getWebsite() {
        return website;
    }

    public boolean isCompany(){
        return type == ProfileType.COMPANY;
    }

    public String getHeadline(){
       return companyName !=null && !companyName.isBlank() ? companyName : displayName;
    }

    public void update(String displayName, String bio, String niche, String instagramHandle, String location, String avatarUrl, String companyName, String website){
       this.displayName = displayName;
       this.bio = bio;
       this.niche = niche;
       this.instagramHandle = instagramHandle;
       this.location = location;
       this.avatarUrl = avatarUrl;
       this.companyName = companyName;
       this.website = website;
    }

}
