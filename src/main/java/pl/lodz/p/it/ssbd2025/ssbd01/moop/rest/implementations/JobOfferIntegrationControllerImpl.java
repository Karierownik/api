package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferSystemCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferIntegrationController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;

import java.util.List;

@RestController
@AllArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager", readOnly = true)
public class JobOfferIntegrationControllerImpl implements JobOfferIntegrationController {
    private final JobOfferService jobOfferService;


    @Override
    public ResponseEntity<JobOfferSystemCreateDTO> createJobOffers(List<JobOfferSystemCreateDTO> dtoList) {
        return null;
    }
}
