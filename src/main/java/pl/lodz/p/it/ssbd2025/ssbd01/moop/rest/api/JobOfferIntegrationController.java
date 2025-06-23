package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import jakarta.validation.constraints.NotNull;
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
import java.util.UUID;

@RequestMapping("/internal/job-offers")
public interface JobOfferIntegrationController {


    @PreAuthorize("hasAnyRole('SYSTEM')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createJobOffers(@RequestBody List<JobOfferSystemCreateDTO> dtoList);

    @PreAuthorize("hasAnyRole('SYSTEM')")
    @GetMapping(path = "hash",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<JobOfferHashDTO>> findJobOffersHashes();

    //MOOP-25
    @PreAuthorize("hasAnyRole('SYSTEM')")
    @PostMapping(value = "/archive", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> archiveJobOffers(@RequestBody @NotNull List<UUID> jobOffers);
}
