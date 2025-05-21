package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import org.springframework.http.ResponseEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferApplicationController;

public class JobOfferApplicationControllerImpl implements JobOfferApplicationController {
    @Override
    public ResponseEntity<JobOfferApplicationOutputDTO> findMyJobOfferApplications() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
