package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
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
    @Operation(
            summary = "MOOP.18 - Get all specialisations. Allowed roles: ANONYMOUS, CANDIDATE, MODERATOR, ADMIN"
    )
    @ApiResponse(responseCode = "200", description = "List of specialisations", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SpecialisationOutputDTO.class)))
    @ApiResponse(responseCode = "204", description = "No specialisations found")
    @ApiResponse(responseCode = "400", description = "Invalid RSQL syntax", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.request.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Failed to parse RSQL query", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.parse.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid property specified in RSQL condition", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.property.specified.for.condition.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("permitAll()")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<SpecialisationOutputDTO>> getAllSpecialisations(@RequestParam(required = false) String filter);

    @Operation(
            summary = "MOOP.18 - Get all specialisations paginated. Allowed roles: ANONYMOUS, CANDIDATE, MODERATOR, ADMIN"
    )
    @ApiResponse(responseCode = "200", description = "Paginated list of specialisations", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = PageDTO.class)))
    @ApiResponse(responseCode = "400", description = "Invalid RSQL syntax", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.request.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Failed to parse RSQL query", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.parse.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid property specified in RSQL condition", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.property.specified.for.condition.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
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
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have the required role to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Domain not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "domain.not.found.exception")), content = { @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Conflict, the specialisation already exists", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "specialisation.already.exists.exception")), content = { @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createSpecialisation(@Valid @RequestBody SpecialisationCreateDTO specialisationDTO);

    //MOOP-20
    @Operation(
            summary = "MOOP.20 - Get specialisation for update. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Specialisation for update", headers = @Header(name = HttpHeaders.ETAG, description = "ETag of the specialisation", schema = @Schema(type = "string")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SpecialisationOutputForUpdateDTO.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have required roles", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Specialisation not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "specialisation.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/{id}")
    ResponseEntity<SpecialisationOutputForUpdateDTO> getSpecialisationForUpdate(@PathVariable UUID id);

    @Operation(
            summary = "MOOP.20 - Update specialisation. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Specialisation updated successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SpecialisationOutputDTO.class)))
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated",  extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have required roles", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Specialisation or domain not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "specialisation.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Specialisation with the same name already exists", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "specialisation.already.exists.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "412", description = "ETag not matching", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))

    @ApiResponse(responseCode = "412", description = "Fields that should not be changed were changed", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "exception.precondition.failed")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Technology updated by other request", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "optimistic.lock.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PatchMapping()// ID already present in DTO for
    ResponseEntity<SpecialisationOutputDTO> updateSpecialisation(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch, //@PathVariable UUID id,
                                                                 @RequestBody SpecialisationUpdateDTO specialisationDTO);

    //MOOP-21
    @Operation(
            summary = "MOOP.21 - Delete specialisation. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Specialisation deleted successfully")
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have required roles", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Specialisation is used by job offers", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.with.specialisation.exists.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteSpecialisation(@PathVariable UUID id);
}
