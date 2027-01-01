package se.connectly.profile;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.connectly.user.AppUser;
import se.connectly.user.Role;
import se.connectly.user.UserService;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
public class ProfileService {

    private final ProfileRepository profiles;
    private final UserService userService;

    public ProfileService(ProfileRepository profiles, UserService userService) {
        this.profiles = profiles;
        this.userService = userService;
    }

    @Transactional
    public Profile getOrCreateMyProfile(String keycloakId){
        AppUser user = userService.findByKeycloakId(keycloakId)
                .orElseThrow(()-> new IllegalStateException("Kunde inte hitta användare!"));

        return profiles.findByUserId(user.getId())
                .orElseGet(()-> createProfile(user));
    }
    @Transactional(readOnly = true)
    public Optional<Profile> findBySlug(String slug){
        return profiles.findBySlug(slug);

    }

    @Transactional
    public void updateMyProfile(String keycloakId, ProfileForm form){
        Profile profile = getOrCreateMyProfile(keycloakId);

        String companyName = profile.isCompany() ? form.companyName(): null;

        String website = profile.isCompany() ? form.website(): null;

        profile.update(
                form.displayName(),
                form.bio(), form.niche(),
                form.instagramHandle(),
                form.location(),
                form.avatarUrl(),
                companyName,
                website);
        profile.updateImages(form.coverUrl(), form.work1Url(), form.work2Url(), form.work3Url());
    }

    @Transactional(readOnly = true)
    public List<Profile> findByIds(Collection<UUID> ids) {
        return profiles.findAllById(ids);
    }

    /** De senaste företagen som har fyllt i sitt företagsnamn. Visas i bandet på startsidan. */
    @Transactional(readOnly = true)
    public List<Profile> findCompaniesWithName() {
        return profiles.findTop20ByTypeAndCompanyNameIsNotNullOrderByCreatedAtDesc(ProfileType.COMPANY);
    }

    private Profile createProfile(AppUser user){

        String name = user.getDisplayName();
        if (name == null || name.isBlank()){
            name = "Ny kreatör";
        }

        String slug = uniqueSlug(toSlug(name));

        ProfileType type = user.getRole() == Role.COMPANY ?
                ProfileType.COMPANY : ProfileType.CREATOR;

        Profile profile = new Profile(user.getId(), slug, name, type);


        return profiles.save(profile);
    }


    private String toSlug(String name){
       String slug = name.toLowerCase()
                .replace("å","a")
                .replace("ä", "a")
                .replace("ö", "o")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

       return slug.isEmpty()? "kreator": slug;
    }

    private String uniqueSlug(String base){
        String slug = base;
        int i =2;

        while (profiles.findBySlug(slug).isPresent()){
            slug = base + "-" + i;
            i++;
        }
        return slug;
    }
}
