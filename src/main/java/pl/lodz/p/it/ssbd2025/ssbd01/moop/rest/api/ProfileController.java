package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileAccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileNotFoundException;

import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/profiles")
public interface ProfileController {

    //MOOP-1
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createProfile(@AuthenticationPrincipal String login, @RequestBody ProfileCreateDTO profileCreateDTO);

    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping(path = "/self",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> findSelfProfile(@AuthenticationPrincipal String login);

    //MOOP-2
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping(path = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> findByAccountLogin(@RequestParam String login) throws
            ProfileNotFoundException;

    //MOOP-3
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @PatchMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> updateProfile(@RequestParam String login, @RequestBody @Valid ProfileUpdateDTO profileUpdateDTO);

    //MOOP-3
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @PostMapping(path = "/technology/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> addTechnology(@RequestParam String login, @PathVariable UUID id);

    //MOOP-3
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @PostMapping(path = "/location/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> addLocation(@RequestParam String login, @PathVariable UUID id);

    //MOOP-3
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @DeleteMapping(path = "/technology/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> deleteTechnology(@RequestParam String login, @PathVariable UUID id);

    //MOOP-3
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @DeleteMapping(path = "/location/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> deleteLocation(@RequestParam String login, @PathVariable UUID id);
}
