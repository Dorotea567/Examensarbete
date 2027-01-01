package se.connectly.profile;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface ProfileRepository extends JpaRepository<Profile, UUID> {

    Optional<Profile> findByUserId(UUID userId);

    Optional<Profile> findBySlug(String slug);

    List<Profile> findTop20ByTypeAndCompanyNameIsNotNullOrderByCreatedAtDesc(ProfileType type);
}
