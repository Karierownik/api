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
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ValidationProblemDetailsDto;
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
    @Operation(
            summary = "MOOP.14 - Get all technologies. Allowed roles: ANONYMOUS, CANDIDATE, MODERATOR, ADMIN"
    )
    @ApiResponse(responseCode = "200", description = "List of technologies", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TechnologyOutputDTO.class)))
    @ApiResponse(responseCode = "204", description = "No technologies found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema()))
    @ApiResponse(responseCode = "400", description = "Invalid RSQL syntax", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.request.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Failed to parse RSQL query", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.parse.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid property specified in RSQL condition", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.property.specified.for.condition.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("permitAll()")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<TechnologyOutputDTO>> getAllTechnologies(@RequestParam(required = false) String filter);

    @Operation(
            summary = "MOOP.18 - Get all technologies with pagination for filtering. Allowed roles: ANONYMOUS, CANDIDATE, MODERATOR, ADMIN"
    )
    @ApiResponse(responseCode = "200", description = "Page of technologies", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TechnologyOutputDTO.class)))
    @ApiResponse(responseCode = "400", description = "Invalid RSQL syntax", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.request.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Failed to parse RSQL query", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.parse.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid property specified in RSQL condition", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.property.specified.for.condition.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("permitAll()")
    @GetMapping(value = "paginated", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<PageDTO<TechnologyOutputDTO>> getAllTechnologiesPageable(@RequestParam(required = false) String filter,
                                                                            Pageable pageable);

    //MOOP-15
    @Operation(
            summary = "MOOP.15 - Create a new technology. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "201", description = "Technology created successfully, no content returned", headers = {@Header(name = HttpHeaders.LOCATION, description = "Uri to created technology", schema = @Schema(type = "string"))})
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = {@Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class))})
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have the required role to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Conflict, the technology name already exists", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "technology.name.already.exists.exception")), content = {@Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createTechnology(@Valid @RequestBody TechnologyCreateDTO technologyCreateDTO);

    //MOOP-16
    @Operation(
            summary = "MOOP.16 - Find technology. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Technology", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TechnologyOutputForUpdateDTO.class)), headers = {@Header(name = HttpHeaders.ETAG, description = "Signature of fields that should not be changed")})
    @ApiResponse(responseCode = "404", description = "Technology not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "technology.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/{id}")
    ResponseEntity<TechnologyOutputForUpdateDTO> getTechnologyForUpdate(@PathVariable UUID id);

    @Operation(
            summary = "MOOP.16 - Update technology. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Technology", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TechnologyOutputForUpdateDTO.class)), headers = {@Header(name = HttpHeaders.ETAG, description = "Signature of fields that should not be changed")})
    @ApiResponse(responseCode = "404", description = "Technology not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "technology.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "412", description = "Fields that should not be changed were changed", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "exception.precondition.failed")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Technology updated by other request", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "optimistic.lock.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Technology with given name already exists", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "technology.name.already.exists.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PatchMapping()
    ResponseEntity<TechnologyOutputDTO> updateTechnology(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch, @RequestBody TechnologyUpdateDTO technologyUpdateDTO);


    //MOOP-17
    @Operation(
            summary = "MOOP.17 - Delete technology. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Technology deleted")
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Technology is used in job offers", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.with.technology.exists.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteTechnology(@PathVariable UUID id);


    @Operation(
            summary = "Upload image for technology. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Image uploaded", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TechnologyOutputDTO.class)))
    @ApiResponse(responseCode = "400", description = "File is not selected", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "no.file.selected.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "File has invalid type", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "bad.filetype")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Technology not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "technology.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "500", description = "Image deletion error", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "image.delete.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "500", description = "Image upload error", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "image.upload.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(value = "/{id}/upload")
    ResponseEntity<TechnologyOutputDTO> uploadTechnologyImage(@PathVariable UUID id, @RequestParam("file") MultipartFile file);


    @Operation(
            summary = "Remove technology image. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Image removed", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TechnologyOutputDTO.class)))
    @ApiResponse(responseCode = "404", description = "Technology not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "technology.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "500", description = "Image deletion error", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "image.delete.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping(value = "/{id}/image")
    ResponseEntity<Void> removeTechnologyImage(@PathVariable UUID id);

}
