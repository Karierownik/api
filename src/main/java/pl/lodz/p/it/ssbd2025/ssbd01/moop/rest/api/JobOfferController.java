package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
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
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping("/matching")
    ResponseEntity<List<JobOfferWithMatchScoreOutputDTO>> findMatchingJobOffers(@AuthenticationPrincipal String login);

    //MOOP-6 -> MOOP-8
    @PreAuthorize("permitAll()")
    @GetMapping("/published")
    ResponseEntity<List<JobOfferOutputDTO>> findAllPublishedJobOffers(@RequestParam(value = "filter", required = false) String filter);

    //MOOP-9
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/{id}")
    ResponseEntity<JobOfferDetailsOutputDTO> findJobOfferById(@PathVariable UUID id);

    //MOOP-8
    @PreAuthorize("permitAll()")
    @GetMapping("/published/{id}")
    ResponseEntity<JobOfferDetailsOutputDTO> findPublishedJobOfferById(@PathVariable UUID id);

    @PreAuthorize("permitAll()")
    @GetMapping(value = "locations/paginated",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<PageDTO<LocationOutputDTO>> findAllLocations(@RequestParam(value = "name", required = false) String name, Pageable pageable);

    //MOOP-10
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createJobOffer(@Valid @RequestBody JobOfferCreateDTO jobOfferCreateDTO);

    //MOOP-11
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PatchMapping
    ResponseEntity<JobOfferDetailsOutputDTO> updateJobOffer(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch,
                                                     @RequestBody @Valid JobOfferUpdateDTO jobOfferUpdateDTO);

    //MOOP-12
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping("/{id}/publish")
    ResponseEntity<Void> publishJobOffer(@PathVariable UUID id);

    //MOOP-13
    @Operation(
            summary = "Delete job offer",
            description = "Deletes job offer with given id"
    )
    @ApiResponse(responseCode = "200", description = "Job offer", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = JobOfferOutputDTO.class)))
    @ApiResponse(responseCode = "404", description = "Job offer not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Job offer have been published", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteJobOffer(@PathVariable UUID id);

    //MOOP-22
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping()
    ResponseEntity<PageDTO<JobOfferOutputDTO>> findJobOffersByStatus(@RequestParam(value = "filter", required = false) String filter, Pageable pageable);

    //MOOP-24
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping("/{id}/archive")
    ResponseEntity<Void> archiveJobOffer(@PathVariable UUID id);
}
