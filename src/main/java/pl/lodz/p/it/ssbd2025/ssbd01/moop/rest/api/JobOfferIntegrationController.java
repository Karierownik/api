package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferHashDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferSystemCreateDTO;

import java.util.List;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping("/internal/job-offers")
public interface JobOfferIntegrationController {

    @PreAuthorize("permitAll()")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createJobOffers(@RequestBody List<JobOfferSystemCreateDTO> dtoList);

    @PreAuthorize("permitAll()")
    @GetMapping(path = "hash",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<JobOfferHashDTO>> findJobOffersHashes();
}
