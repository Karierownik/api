package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.ProfileUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileLocationAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileTechnologyAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileAccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileLocationNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileTechnologyNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.ProfileController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.ProfileService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.ProfileMapper;

import java.net.URI;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RestController
@RequiredArgsConstructor
public class ProfileControllerImpl implements ProfileController {

    private final ProfileService profileService;

    @Override
    public ResponseEntity<Void> createProfile(String login) throws
            ProfileAccountNotFoundException,
            ProfileAlreadyExistsException {
        Profile createdProfile = profileService.createProfile(login);
        String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        String profileCreateUrl = "%s" + APPLICATION_CONTEXT + "/profiles/%s";
        return ResponseEntity.created(URI.create(profileCreateUrl.formatted(rootUrl, createdProfile.getId()))).build();
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> findById(UUID id) throws
            ProfileNotFoundException {
        return ResponseEntity.ok(ProfileMapper.toProfileOutputDTO(profileService.findById(id)));
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> findByAccountLogin(String login) throws
            ProfileNotFoundException {
        return ResponseEntity.ok(ProfileMapper.toProfileOutputDTO(profileService.findByAccountLogin(login)));
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> updateProfile(String login, ProfileUpdateDTO profileUpdateDTO) throws
            ProfileNotFoundException,
            ProfileTechnologyNotFoundException,
            ProfileLocationNotFoundException {
        Profile profile = ProfileMapper.toProfile(profileUpdateDTO);

        // bo konto bedzie z contextu
        profile.setAccount(new Account(login, null, null, null, null, null));

        return ResponseEntity.ok(ProfileMapper.toProfileOutputDTO(profileService.updateProfile(profile)));
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> addTechnology(String login, UUID id) throws
            ProfileTechnologyNotFoundException,
            ProfileTechnologyAlreadyExistsException,
            ProfileNotFoundException {
        return ResponseEntity.ok(ProfileMapper.toProfileOutputDTO(profileService.addTechnology(login, id)));
    }

    @Override
    public ResponseEntity<ProfileOutputDTO> addLocation(String login, UUID id) throws
            ProfileLocationNotFoundException,
            ProfileLocationAlreadyExistsException,
            ProfileNotFoundException {
        return ResponseEntity.ok(ProfileMapper.toProfileOutputDTO(profileService.addLocation(login, id)));
    }

    @Override
    public ResponseEntity<Void> deleteTechnology(String login, UUID id) throws
            ProfileNotFoundException {
        profileService.deleteTechnology(login, id);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> deleteLocation(String login, UUID id) throws
            ProfileNotFoundException {
        profileService.deleteLocation(login, id);
        return ResponseEntity.ok().build();
    }
}
