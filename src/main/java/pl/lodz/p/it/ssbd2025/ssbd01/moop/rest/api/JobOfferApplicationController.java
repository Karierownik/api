package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;

@RestController
@RequestMapping("/job-offer-applications")
public interface JobOfferApplicationController {

    //MOOP-7
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping()
    ResponseEntity<JobOfferApplicationOutputDTO> findMyJobOfferApplications();
}
