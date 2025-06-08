package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferApplicationController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferApplicationService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobApplicationMapper;

import java.util.List;

@RequiredArgsConstructor
@RestController
@MethodCallLogged
@Transactional(propagation = Propagation.NEVER, readOnly = true, transactionManager = "moopTransactionManager")
public class JobOfferApplicationControllerImpl implements JobOfferApplicationController {

    private final JobOfferApplicationService jobOfferApplicationService;

    @Override
    public ResponseEntity<List<JobOfferApplicationOutputDTO>> findMyJobOfferApplications(String login) {
        return ResponseEntity.ok(jobOfferApplicationService.getJobOffersForUser(login).stream().map(JobApplicationMapper.INSTANCE::toJobOfferApplicationOutputDTO).toList());
    }
}
