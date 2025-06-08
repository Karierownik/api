package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

import java.util.List;

@RestController
@RequestMapping(APPLICATION_CONTEXT + "/job-offer-applications")
public interface JobOfferApplicationController {

    //MOOP-7
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping()
    ResponseEntity<List<JobOfferApplicationOutputDTO>> findMyJobOfferApplications(@AuthenticationPrincipal String login);
}
