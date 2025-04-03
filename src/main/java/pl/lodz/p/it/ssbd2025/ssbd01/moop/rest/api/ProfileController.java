package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.ProfileUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileLocationAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileTechnologyAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileAccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileLocationNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileTechnologyNotFoundException;

import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/profiles")
public interface ProfileController {

    /* create */
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createProfile(@RequestParam String login) throws
            ProfileAccountNotFoundException,
            ProfileAlreadyExistsException;

    /* read */
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> findById(@PathVariable UUID id) throws
            ProfileNotFoundException;

    @GetMapping(path = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> findByAccountLogin(@RequestParam String login) throws
            ProfileNotFoundException;

    @PatchMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> updateProfile(@RequestParam String login, @RequestBody ProfileUpdateDTO profileUpdateDTO) throws
            ProfileNotFoundException,
            ProfileTechnologyNotFoundException,
            ProfileLocationNotFoundException;


    /* update */
    @PostMapping(path = "/technology/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> addTechnology(@RequestParam String login, @PathVariable UUID id) throws
            ProfileTechnologyNotFoundException,
            ProfileTechnologyAlreadyExistsException,
            ProfileNotFoundException;


    @PostMapping(path = "/location/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> addLocation(@RequestParam String login, @PathVariable UUID id) throws
            ProfileLocationNotFoundException,
            ProfileLocationAlreadyExistsException,
            ProfileNotFoundException;

    /* delete */
    @DeleteMapping(path = "/technology/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> deleteTechnology(@RequestParam String login, @PathVariable UUID id) throws
            ProfileNotFoundException;

    @DeleteMapping(path = "/location/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> deleteLocation(@RequestParam String login, @PathVariable UUID id) throws
            ProfileNotFoundException;
}
