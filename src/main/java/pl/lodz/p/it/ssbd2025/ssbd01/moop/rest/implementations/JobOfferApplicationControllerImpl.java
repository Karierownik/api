package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferApplicationController;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager", readOnly = true)
@MethodCallLogged
public class JobOfferApplicationControllerImpl implements JobOfferApplicationController {
    @Override
    public ResponseEntity<JobOfferApplicationOutputDTO> findMyJobOfferApplications() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
