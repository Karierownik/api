package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferSystemCreateDTO;

import java.util.List;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/internal/job-offers")
public interface JobOfferIntegrationController {

    @PreAuthorize("permitAll()")
    @PostMapping
    ResponseEntity<JobOfferSystemCreateDTO> createJobOffers(@RequestBody List<JobOfferSystemCreateDTO> dtoList);
}
