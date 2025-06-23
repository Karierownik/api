package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferHashDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferSystemCreateDTO;

import java.util.List;
import java.util.UUID;

@RequestMapping("/internal/job-offers")
public interface JobOfferIntegrationController {


    //MOOP.23
    @Operation(
            summary = "MOOP.23 - Add sent job offers in batch. Allowed roles: System"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Job offers were processed",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = JobOfferHashDTO[].class)
            )
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized the user is not authenticated",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "unauthorized")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "403",
            description = "Forbidden, the user does not have the required role",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "access.denied.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @PreAuthorize("hasAnyRole('SYSTEM')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createJobOffers(@RequestBody List<JobOfferSystemCreateDTO> dtoList);


    @Operation(
            summary = "MOOP31 - Fetch hashes of external published job offers. Allowed roles: System"
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of job offer hashes",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = JobOfferHashDTO[].class)
            )
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized the user is not authenticated",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "unauthorized")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "403",
            description = "Forbidden, the user does not have the required role",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "access.denied.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @PreAuthorize("hasAnyRole('SYSTEM')")
    @GetMapping(path = "hash",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<JobOfferHashDTO>> findJobOffersHashes();

    //MOOP-25
    @Operation(
            summary = "MOOP.25 - Delete sent job offers in batch. Allowed roles: System"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Job offers were processed",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema()
            )
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized the user is not authenticated",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "unauthorized")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "403",
            description = "Forbidden, the user does not have the required role",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "access.denied.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @PreAuthorize("hasAnyRole('SYSTEM')")
    @PostMapping(value = "/archive", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> archiveJobOffers(@RequestBody @NotNull List<UUID> jobOffers);
}
