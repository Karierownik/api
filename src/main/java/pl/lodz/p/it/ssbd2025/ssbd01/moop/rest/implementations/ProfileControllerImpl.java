package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.ProfileController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.ProfileService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.ProfileMapper;

import java.net.URI;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ProfileControllerImpl implements ProfileController {
    private final ProfileService profileService;

    private static final String PROFILE_CREATE_URL = "%s/api/profiles/%s";

    @Override
    public ResponseEntity<Void> createProfile(String login, ProfileCreateDTO profileCreateDTO) {
        Set<UUID> locations = (profileCreateDTO.locations() != null) ? profileCreateDTO.locations() : Set.of();
        Set<UUID> technologies = (profileCreateDTO.technologies() != null) ? profileCreateDTO.technologies() : Set.of();
           Profile createdProfile = profileService.createProfile(
                    login,
                    ProfileMapper.INSTANCE.toProfile(profileCreateDTO),
                    locations,
                    technologies);
    String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(PROFILE_CREATE_URL.formatted(rootUrl,createdProfile.getId()))).build();
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> findSelfProfile(String login) {
        ProfileOutputDTO profile = ProfileMapper.INSTANCE.toProfileOutputDto(
            profileService.findByAccountLogin(login)
        );
        return ResponseEntity.ok().eTag(profile.obtainEtag()).body(profile);
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> findByAccountLogin(String login) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> updateProfile(String login, ProfileUpdateDTO profileUpdateDTO) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> addTechnology(String login, UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> addLocation(String login, UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<Void> deleteTechnology(String login, UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<Void> deleteLocation(String login, UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
