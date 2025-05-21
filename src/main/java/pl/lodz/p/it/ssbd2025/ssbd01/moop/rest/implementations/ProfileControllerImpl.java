package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.ProfileController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ProfileControllerImpl implements ProfileController {

    @Override
    public ResponseEntity<Void> createProfile(String login) {
        throw new UnsupportedOperationException("Not supported yet.");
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
