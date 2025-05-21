package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import org.springframework.http.ResponseEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferController;

import java.util.List;
import java.util.UUID;

public class JobOfferControllerImpl implements JobOfferController {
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
        throw new UnsupportedOperationException("Not supported yet.");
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
