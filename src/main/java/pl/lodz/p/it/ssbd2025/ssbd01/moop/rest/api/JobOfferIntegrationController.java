package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferSystemCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.util.List;

@RestController
@RequestMapping("/internal/job-offers")
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager")
@MethodCallLogged
public interface JobOfferIntegrationController {

    @PreAuthorize("permitAll()")
    @PostMapping
    ResponseEntity<JobOfferSystemCreateDTO> createJobOffers(@RequestBody List<JobOfferSystemCreateDTO> dtoList);
}
