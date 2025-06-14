package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.*;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferDetailsOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferUpdateDTO;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RestController
@RequestMapping(APPLICATION_CONTEXT + "/job-offers")
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager")
@MethodCallLogged
public interface JobOfferController {

    //MOOP-4
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping("/apply")
    ResponseEntity<Void> applyForJobOffer();

    //MOOP-5
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping("/matching")
    ResponseEntity<List<JobOfferWithMatchScoreOutputDTO>> findMatchingJobOffers(@AuthenticationPrincipal String login);

    //MOOP-6 -> MOOP-8
    @PreAuthorize("permitAll()")
    @GetMapping("/published")
    ResponseEntity<List<JobOfferOutputDTO>> findAllPublishedJobOffers(@RequestParam(value = "filter", required = false) String filter);

    //MOOP-9
    @PreAuthorize("permitAll()")
    @GetMapping("/{id}")
    ResponseEntity<JobOfferDetailsOutputDTO> findJobOfferById(@PathVariable UUID id);

    //MOOP-10
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createJobOffer(@Valid @RequestBody JobOfferCreateDTO jobOfferCreateDTO);

    //MOOP-11
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PatchMapping("/{id}")
    ResponseEntity<JobOfferOutputDTO> updateJobOffer(@PathVariable UUID id, @RequestBody JobOfferUpdateDTO jobOfferUpdateDTO);

    //MOOP-12
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping("/{id}/publish")
    ResponseEntity<Void> publishJobOffer(@PathVariable UUID id);

    //MOOP-13
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteJobOffer(@PathVariable UUID id);

    //MOOP-22
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping("/unverified")
    ResponseEntity<List<JobOfferOutputDTO>> findUnverifiedJobOffers();

    //MOOP-24
    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping("/{id}/archive")
    ResponseEntity<Void> archiveJobOffer(@PathVariable UUID id);
}
