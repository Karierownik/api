package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferShortApplicationOutputDTO;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RestController
@RequestMapping(APPLICATION_CONTEXT + "/job-offer-applications")
public interface JobOfferApplicationController {

    //MOOP-7
    @Operation( summary = "MOOP.7 - Find my job offer applications. Allowed roles: CANDIDATE")
    @ApiResponse( responseCode = "200", description = "List of job offer applications", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = JobOfferApplicationOutputDTO.class)
    ))
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")
            )))
    @ApiResponse( responseCode = "403", description = "Access denied", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception"))
    ))
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping()
    ResponseEntity<List<JobOfferApplicationOutputDTO>> findMyJobOfferApplications(@AuthenticationPrincipal String login);

    @Operation( summary = "Check if user applied for this job offer. Allowed roles: CANDIDATE")
    @ApiResponse( responseCode = "200", description = "Job offer application found", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = JobOfferShortApplicationOutputDTO.class)
    ))
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")
            )))
    @ApiResponse( responseCode = "403", description = "Access denied", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception"))
    ))
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping(path = "{jobOfferId}")
    ResponseEntity<JobOfferShortApplicationOutputDTO> findMyApplicationByJobOfferId(@PathVariable("jobOfferId") UUID id,
                                                                                    @AuthenticationPrincipal String login);

    // MOOP-4
    @Operation( summary = "MOOP.4 - Create job offer application. Allowed roles: CANDIDATE")
    @ApiResponse( responseCode = "201", description = "Job offer application created",
            headers = {
                    @io.swagger.v3.oas.annotations.headers.Header(name = "Location",
                            description = "URI of the created job offer application",
                            schema = @Schema(type = "string", format = "uri"))
            },
            content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema()
    ))
    @ApiResponse( responseCode = "400", description = "No file selected", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "no.file.selected.exception"))
    ))
    @ApiResponse( responseCode = "400", description = "Invalid file type", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "bad.file.type.exception"))
    ))
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")
    )))
    @ApiResponse( responseCode = "403", description = "Access denied", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception"))
    ))
    @ApiResponse( responseCode = "404", description = "Job offer not found", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.not.found.exception"))
    ))
    @ApiResponse(responseCode = "500", description = "File upload error", content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = ProblemDetailsDto.class),
            extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "image.upload.exception"))
    ))
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @PostMapping(value = "{jobOfferId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<Void> createJobOfferApplication(@PathVariable("jobOfferId") UUID jobOfferId,
                                                   @RequestBody MultipartFile file);
}
