package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationUpdateDTO;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/specialisations")
public interface SpecialisationController {

    //MOOP-18
    @PreAuthorize("permitAll()")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<SpecialisationOutputDTO>> getAllSpecialisations(@RequestParam(required = false) String filter);

    //MOOP-19
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createSpecialisation(@Valid @RequestBody SpecialisationCreateDTO specialisationDTO);

    //MOOP-20
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/{id}")
    ResponseEntity<SpecialisationOutputForUpdateDTO> getSpecialisationForUpdate(@PathVariable UUID id);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PatchMapping()// ID already present in DTO for
    ResponseEntity<SpecialisationOutputDTO> updateSpecialisation(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch, //@PathVariable UUID id,
                                                                 @RequestBody SpecialisationUpdateDTO specialisationDTO);

    //MOOP-21
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteSpecialisation(@PathVariable UUID id);
}
