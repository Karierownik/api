package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ValidationProblemDetailsDto;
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

    @PreAuthorize("permitAll()")
    @GetMapping(value = "paginated", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<PageDTO<SpecialisationOutputDTO>> getAllSpecialisationsPageable(@RequestParam(required = false) String filter, Pageable pageable);

    //MOOP-19
    @Operation(
            summary = "Create a new specialisation",
            description = "Allows a moderator to create a new specialisation. Requires the user to have the MODERATOR role."
    )
    @ApiResponse(responseCode = "201", description = "Specialisation created successfully, no content returned", headers = {@Header(name = HttpHeaders.LOCATION, description = "Uri to created specialisation", schema = @Schema(type = "string"))})
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = { @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class))})
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated or does not have the required role", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have permission to perform this action", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Domain not found", content = { @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Conflict, the specialisation already exists", content = { @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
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
