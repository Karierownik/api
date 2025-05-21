package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationUpdateDTO;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/specialisations")
public interface SpecialisationController {

    //MOOP-18
    @PreAuthorize("permitAll()")
    @GetMapping()
    ResponseEntity<List<SpecialisationOutputDTO>> getAllSpecialisations();

    //MOOP-19
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping()
    ResponseEntity<SpecialisationOutputDTO> createSpecialisation(@RequestBody SpecialisationCreateDTO specialisationDTO);

    //MOOP-20
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/{id}")
    ResponseEntity<SpecialisationOutputForUpdateDTO> getSpecialisationForUpdate(@PathVariable UUID id);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PatchMapping("/{id}")
    ResponseEntity<SpecialisationOutputDTO> updateSpecialisation(@PathVariable UUID id, @RequestBody SpecialisationUpdateDTO specialisationDTO);

    //MOOP-21
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteSpecialisation(@PathVariable UUID id);
}
