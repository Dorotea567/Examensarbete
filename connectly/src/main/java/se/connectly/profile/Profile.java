package se.connectly.profile;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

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

    @Column(name = "cover_url")
    private String coverUrl;

    @Column(name = "work1_url")
    private String work1Url;

    @Column(name = "work2_url")
    private String work2Url;

    @Column(name = "work3_url")
    private String work3Url;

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

    public String getCoverUrl() {
        return coverUrl;
    }

    public String getWork1Url() {
        return work1Url;
    }

    public String getWork2Url() {
        return work2Url;
    }

    public String getWork3Url() {
        return work3Url;
    }

    /** Bilderna som är ifyllda, i ordning. Tom lista om inga finns. */
    public List<String> getWorks() {
        return Stream.of(work1Url, work2Url, work3Url).filter(Objects::nonNull).toList();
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

    public void updateImages(String coverUrl, String work1Url, String work2Url, String work3Url) {
        this.coverUrl = coverUrl;
        this.work1Url = work1Url;
        this.work2Url = work2Url;
        this.work3Url = work3Url;
    }

}
