package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferShortApplicationOutputDTO;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RestController
@RequestMapping(APPLICATION_CONTEXT + "/job-offer-applications")
public interface JobOfferApplicationController {

    //MOOP-7
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping()
    ResponseEntity<List<JobOfferApplicationOutputDTO>> findMyJobOfferApplications(@AuthenticationPrincipal String login);

    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping(path = "{jobOfferId}")
    ResponseEntity<JobOfferShortApplicationOutputDTO> findMyApplicationByJobOfferId(@PathVariable("jobOfferId") UUID id,
                                                                                    @AuthenticationPrincipal String login);

    // MOOP-4
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @PostMapping(value = "{jobOfferId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<Void> createJobOfferApplication(@PathVariable("jobOfferId") UUID jobOfferId,
                                                   @RequestBody MultipartFile file);
}
