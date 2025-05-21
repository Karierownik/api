package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyUpdateDTO;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/technologies")
public interface TechnologyController {

    //MOOP-14
    @PreAuthorize("permitAll()")
    @GetMapping()
    ResponseEntity<List<TechnologyOutputDTO>> getAllTechnologies();

    //MOOP-15
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping()
    ResponseEntity<TechnologyOutputDTO> createTechnology(@RequestBody TechnologyCreateDTO technologyCreateDTO);


    //MOOP-16
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/{id}")
    ResponseEntity<TechnologyOutputForUpdateDTO> getTechnologyForUpdate(@PathVariable UUID id);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PatchMapping("/{id}")
    ResponseEntity<TechnologyOutputDTO> updateTechnology(@PathVariable UUID id, @RequestBody TechnologyUpdateDTO technologyUpdateDTO);


    //MOOP-17
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteTechnology(@PathVariable UUID id);
}
