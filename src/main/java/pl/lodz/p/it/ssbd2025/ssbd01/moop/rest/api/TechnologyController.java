package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyUpdateDTO;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/technologies")
public interface TechnologyController {

    //MOOP-14
    @PreAuthorize("permitAll()")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<TechnologyOutputDTO>> getAllTechnologies(@RequestParam(required = false) String filter);

    //MOOP-15
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createTechnology(@Valid @RequestBody TechnologyCreateDTO technologyCreateDTO);

    //MOOP-16
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/{id}")
    ResponseEntity<TechnologyOutputForUpdateDTO> getTechnologyForUpdate(@PathVariable UUID id);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PatchMapping()
    ResponseEntity<TechnologyOutputDTO> updateTechnology(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch, @RequestBody TechnologyUpdateDTO technologyUpdateDTO);


    //MOOP-17
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteTechnology(@PathVariable UUID id);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(value = "/{id}/upload")
    ResponseEntity<TechnologyOutputDTO> uploadTechnologyImage(@PathVariable UUID id, @RequestParam("file") MultipartFile file);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping(value = "/{id}/image")
    ResponseEntity<Void> removeTechnologyImage(@PathVariable UUID id);

}
