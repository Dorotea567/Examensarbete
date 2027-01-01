package se.connectly.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record ProfileForm(
        @NotBlank @Size(max = 255)
        String displayName,

        @Size(max = 1000)
        String bio,

        @Size(max = 100)
        String niche,

        @Size(max = 100)
        String instagramHandle,

        @Size(max = 100)
        String location,

        @URL(protocol = "https")
        @Size(max = 500)
        String avatarUrl,

        @Size(max = 255)
        String companyName,

        @URL(protocol = "https")
        @Size(max = 500)
        String website,

        @URL(protocol = "https")
        @Size(max = 500)
        String coverUrl,

        @URL(protocol = "https")
        @Size(max = 500)
        String work1Url,

        @URL(protocol = "https")
        @Size(max = 500)
        String work2Url,

        @URL(protocol = "https")
        @Size(max = 500)
        String work3Url
) {
        static ProfileForm from(Profile profile){
                return new ProfileForm(
                        profile.getDisplayName(),
                        profile.getBio(),
                        profile.getNiche(),
                        profile.getInstagramHandle(),
                        profile.getLocation(),
                        profile.getAvatarUrl(),
                        profile.getCompanyName(),
                        profile.getWebsite(),
                        profile.getCoverUrl(),
                        profile.getWork1Url(),
                        profile.getWork2Url(),
                        profile.getWork3Url());
        }
}
