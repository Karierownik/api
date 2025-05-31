package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.security.access.prepost.PreAuthorize;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;

import java.util.Set;
import java.util.UUID;

public interface ProfileService {

    @PreAuthorize("hasRole('CANDIDATE')")
    Profile createProfile(String login, Profile profile, Set<UUID> locationsIds, Set<UUID> technologiesIds);

    @PreAuthorize("hasRole('CANDIDATE')")
    Profile findById(UUID id);

    @PreAuthorize("hasRole('CANDIDATE')")
    Profile findByAccountLogin(String login);

    @PreAuthorize("hasRole('CANDIDATE')")
    Profile updateProfile(Profile profile);

    @PreAuthorize("hasRole('CANDIDATE')")
    Profile addTechnology(String login, UUID technologyUuid);

    @PreAuthorize("hasRole('CANDIDATE')")
    Profile addLocation(String login, UUID locationUuid);

    @PreAuthorize("hasRole('CANDIDATE')")
    void deleteTechnology(String login, UUID technologyUuid);

    @PreAuthorize("hasRole('CANDIDATE')")
    void deleteLocation(String login, UUID locationUuid);
}
