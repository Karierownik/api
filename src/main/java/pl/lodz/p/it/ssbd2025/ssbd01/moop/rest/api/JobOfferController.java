package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTOWithLinks;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ValidationProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LocationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.*;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RestController
@RequestMapping(APPLICATION_CONTEXT + "/job-offers")
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager")
@MethodCallLogged
public interface JobOfferController {

    //MOOP-5
    @Operation(
            summary = "MOOP.5 - Find job offers matching to candidate profile. Allowed roles: CANDIDATE"
    )
    @ApiResponse(responseCode = "200", description = "List of job offers matching candidate profile", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = JobOfferWithMatchScoreOutputDTO[].class))))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Profile not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "profile.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have required roles", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping("/matching")
    ResponseEntity<List<JobOfferWithMatchScoreOutputDTO>> findMatchingJobOffers(@AuthenticationPrincipal String login);

    //MOOP-6, MOOP-8
    @Operation(
            summary = "MOOP.6, MOOP.8 - Find all published job offers. Allowed roles: ANONYMOUS, CANDIDATE, MODERATOR, ADMIN"
    )
    @ApiResponse(responseCode = "200", description = "List of published job offers", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = JobOfferOutputDTO[].class))))
    @ApiResponse(responseCode = "204", description = "No content, no job offers found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
    @ApiResponse(responseCode = "400", description = "Invalid RSQL syntax", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.request.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Failed to parse RSQL query", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.parse.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid property specified in RSQL condition", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.property.specified.for.condition.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("permitAll()")
    @GetMapping("/published")
    ResponseEntity<PageDTOWithLinks<JobOfferOutputDTO>> findAllPublishedJobOffers(@RequestParam(value = "filter", required = false) String filter, Pageable pageable, HttpServletRequest request);

    //MOOP-9
    @Operation(
            summary = "MOOP.9 - Find job offer by ID. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Job offer details", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = JobOfferDetailsOutputDTO.class)))
    @ApiResponse(responseCode = "404", description = "Job offer not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have required roles", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/{id}")
    ResponseEntity<JobOfferDetailsOutputDTO> findJobOfferById(@PathVariable UUID id);

    //MOOP-32
    @Operation(
            summary = "MOOP.32 - Find published job offer by ID. Allowed roles: ANONYMOUS, CANDIDATE, MODERATOR, ADMIN"
    )
    @ApiResponse(responseCode = "200", description = "Published job offer details", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = JobOfferDetailsOutputDTO.class)))
    @ApiResponse(responseCode = "404", description = "Published job offer not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("permitAll()")
    @GetMapping("/published/{id}")
    ResponseEntity<JobOfferDetailsOutputDTO> findPublishedJobOfferById(@PathVariable UUID id);

    @Operation(
            summary = "Find all locations."
    )
    @ApiResponse(responseCode = "200", description = "List of locations", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = PageDTO.class))))
    @PreAuthorize("permitAll()")
    @GetMapping(value = "locations/paginated",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<PageDTO<LocationOutputDTO>> findAllLocations(@RequestParam(value = "name", required = false) String name, Pageable pageable);

    //MOOP-10
    @Operation(
            summary = "MOOP.10 - Create a new job offer. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "201", description = "Job offer created successfully, no content returned", headers = {@Header(name = HttpHeaders.LOCATION, description = "Uri to created job offer", schema = @Schema(type = "string"))})
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have the required role to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Specialisation not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "specialisation.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Company not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "company.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Location not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "location.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Technology not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "technology.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Conflict, the job offer with the same title and content already exists", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "duplicated.job.offer.exception")), content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createJobOffer(@Valid @RequestBody JobOfferCreateDTO jobOfferCreateDTO);

    //MOOP-11
    @Operation(
            summary = "MOOP.11 - Edit job offer. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Job offer updated successfully", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = JobOfferDetailsOutputDTO.class)))
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have the required role to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Job offer not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Specialisation not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "specialisation.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Company not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "company.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Location not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "location.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Technology not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "technology.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Conflict, the job offer with the same title and content already exists", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "duplicated.job.offer.exception")), content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Job offer has been updated by another user", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "optimistic.lock.exception")), content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "412", description = "Precondition failed, the job offer has been modified since it was last retrieved", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "exception.precondition.failed")), content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PatchMapping
    ResponseEntity<JobOfferDetailsOutputDTO> updateJobOffer(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch,
                                                     @RequestBody @Valid JobOfferUpdateDTO jobOfferUpdateDTO);

    //MOOP-12
    @Operation(
            summary = "MOOP.12 - Publish Job Offer. Allowed roles:  MODERATOR"
    )
    @ApiResponse(responseCode = "204", description = "Job offer published successfully, no content returned")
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
            description = "Unauthorized the user does not have the required role",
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
    @ApiResponse(
            responseCode = "404",
            description = "Job Offer not found, the specified Job offer does not exist",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "job.offer.not.found.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "409",
            description = "Specified Job offer is archived",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "job.offer.archived.state.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "409",
            description = "Specified Job offer is published",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "job.offer.published.state.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "409",
            description = "Specified Job offer does not have any technologies",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "kob.offer.no.technology.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "409",
            description = "Optimistic lock exception, the job offer data in the database has been modified since it was last read",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "optimistic.lock.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping("/{id}/publish")
    ResponseEntity<Void> publishJobOffer(@PathVariable UUID id);


    //MOOP-13
    @Operation(
            summary = "MOOP.13 - Delete job offer. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Job offer", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = JobOfferOutputDTO.class)))
    @ApiResponse(responseCode = "404", description = "Job offer not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Job offer has been published", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.published.state.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteJobOffer(@PathVariable UUID id);

    //MOOP-22
    @Operation(
            summary = "MOOP.22 - Find job offers using RSQL filtering. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "List of job offers", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = PageDTOWithLinks.class)))
    @ApiResponse(responseCode = "400", description = "Invalid RSQL syntax", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.request.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Failed to parse RSQL query", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.parse.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "400", description = "Invalid property specified in RSQL condition", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "rsql.invalid.property.specified.for.condition.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping()
    ResponseEntity<PageDTOWithLinks<JobOfferOutputDTO>> findAllJobOffers(@RequestParam(value = "filter", required = false) String filter, Pageable pageable, HttpServletRequest request);

    //MOOP-24
    @Operation(
            summary = "MOOP.24 - Archive job offer. Allowed roles: MODERATOR"
    )
    @ApiResponse(responseCode = "200", description = "Job offer archived successfully")
    @ApiResponse(responseCode = "401", description = "User is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have required roles", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Job offer not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.not.found.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Job offer is in pending state", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.pending.state.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Job offer is already archived", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "job.offer.archived.state.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "412", description = "Etag not matching", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "optimistic.lock.exception")), content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping("/{id}/archive")
    ResponseEntity<Void> archiveJobOffer(@PathVariable UUID id);
}
