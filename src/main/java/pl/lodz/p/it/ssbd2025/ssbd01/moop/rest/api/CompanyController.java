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
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanySignedOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyUpdateDTO;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/companies")
public interface CompanyController {


    @Operation(
            summary = "MOOP.28 - Create company. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Company", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Void.class)), headers = {@Header(name = HttpHeaders.LOCATION, description = "Uri to created company")})
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Company with given name already exists", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "company.already.exist.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createCompany(@Valid @RequestBody CompanyCreateDTO companyCreateDTO);

    @Operation(
            summary = "MOOP.27 - Find company for update. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Company", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CompanySignedOutputDTO.class)), headers = {@Header(name = HttpHeaders.ETAG, description = "Signature of fields that should not be changed")})
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Company not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "company.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<CompanySignedOutputDTO> findSignedCompany(@PathVariable UUID id);

    @Operation(
            summary = "MOOP.26 - Find companies. Allowed roles: MODERATOR, CANDIDATE, ADMIN, ANONYMOUS"
    )
    @ApiResponse(responseCode = "200", description = "List of companies", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CompanyOutputDTO[].class)))
    @ApiResponse(responseCode = "204", description = "No companies found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema()))
    @PreAuthorize("permitAll()")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<CompanyOutputDTO>> findAll(@RequestParam(name = "filter", required = false) String name);

    @Operation(
            summary = "Find companies (pagable). Allowed roles: MODERATOR, CANDIDATE, ADMIN, ANONYMOUS"
    )
    @ApiResponse(responseCode = "200", description = "List of companies", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CompanyOutputDTO.class)))
    @PreAuthorize("permitAll()")
    @GetMapping(value = "paginated", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<PageDTO<CompanyOutputDTO>> findAllPageable(@RequestParam(name = "name", required = false) String name, Pageable pageable);

    @Operation(
            summary = "MOOP.27 - Update company. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Company updated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Void.class)))
    @ApiResponse(responseCode = "404", description = "Company not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "company.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "412", description = "Fields that should not be changed were changed", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "exception.precondition.failed")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Company updated by other request", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "optimistic.lock.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Company with given name already exists", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "company.already.exists.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> updateCompany(
            @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) String ifMatch,
            @Valid @RequestBody CompanyUpdateDTO companyUpdateDTO);

    @Operation(
            summary = "Upload image for company",
            description = "Saves image as company logo"
    )
    @ApiResponse(responseCode = "200", description = "File uploaded", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = CompanyOutputDTO.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Company not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "company.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Provided file is not an image", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "bad.filetype")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "File not provided", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "no.file.selected.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "500", description = "Image deletion error", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "image.delete.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "500", description = "Image upload error", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "image.upload.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(value = "/{id}/upload")
    ResponseEntity<CompanyOutputDTO> uploadCompanyImage(@PathVariable UUID id, @RequestParam("file") MultipartFile file);

    @Operation(
            summary = "Delete image for company",
            description = "Deletes company logo image"
    )
    @ApiResponse(responseCode = "200", description = "File deleted", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Void.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Company not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "company.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping(value = "/{id}/image")
    ResponseEntity<Void> removeCompanyImage(@PathVariable UUID id);
}
