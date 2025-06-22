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
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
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

    @PreAuthorize("permitAll()")
    @GetMapping(value = "paginated", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<PageDTO<TechnologyOutputDTO>> getAllTechnologiesPageable(@RequestParam(required = false) String filter,
                                                                            Pageable pageable);

    //MOOP-15
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createTechnology(@Valid @RequestBody TechnologyCreateDTO technologyCreateDTO);

    //MOOP-16
    @Operation(
            summary = "Find technology",
            description = "Retrieves technology with given id for update"
    )
    @ApiResponse(responseCode = "200", description = "Technology", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TechnologyOutputForUpdateDTO.class)), headers = {@Header(name = HttpHeaders.ETAG, description = "Signature of fields that should not be changed")})
    @ApiResponse(responseCode = "404", description = "Technology not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/{id}")
    ResponseEntity<TechnologyOutputForUpdateDTO> getTechnologyForUpdate(@PathVariable UUID id);

    @Operation(
            summary = "Update technology",
            description = "Updates technology"
    )
    @ApiResponse(responseCode = "200", description = "Technology", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TechnologyOutputForUpdateDTO.class)), headers = {@Header(name = HttpHeaders.ETAG, description = "Signature of fields that should not be changed")})
    @ApiResponse(responseCode = "404", description = "Technology not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "412", description = "Fields that should not be changed were changed", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Technology updated by other request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Technology with given name already exists", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Technology with given description already exists", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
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
