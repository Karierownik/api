package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;

import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
public class JobOfferControllerImpl implements JobOfferController {

    private final JobOfferService jobOfferService;

    @Override
    public ResponseEntity<Void> applyForJobOffer() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<List<JobOfferOutputDTO>> getMatchingJobOffers() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<List<JobOfferOutputDTO>> getPublishedJobOffers() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<JobOfferOutputDTO> getJobOfferById(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<JobOfferOutputDTO> createJobOffer(JobOfferCreateDTO jobOfferCreateDTO) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<JobOfferOutputDTO> updateJobOffer(UUID id, JobOfferUpdateDTO jobOfferUpdateDTO) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<Void> publishJobOffer(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<Void> deleteJobOffer(UUID id) {
        jobOfferService.deleteUnpublishedJobOffer(id);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<List<JobOfferOutputDTO>> getUnverifiedJobOffers() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<Void> archiveJobOffer(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
