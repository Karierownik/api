package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.ProfileController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.ProfileService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.ProfileMapper;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ProfileControllerImpl implements ProfileController {
    private final ProfileService profileService;

    @Override
    public ResponseEntity<Void> createProfile(String login, ProfileCreateDTO profileCreateDTO) {
        profileService.createProfile(login, ProfileMapper.INSTANCE.toProfile(profileCreateDTO), profileCreateDTO.locations(), profileCreateDTO.technologies());
        return ResponseEntity.noContent().build();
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
