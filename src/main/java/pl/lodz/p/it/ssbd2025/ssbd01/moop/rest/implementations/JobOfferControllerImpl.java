package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferDetailsOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobOfferMapper;

import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager", readOnly = true)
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
    public ResponseEntity<List<JobOfferOutputDTO>> findAllPublishedJobOffers(String title) {
        List<JobOffer> jobOffers = jobOfferService.findAllPublishedJobOffers(title);
        List<JobOfferOutputDTO> outputDTOs = jobOffers.stream().map(
                JobOfferMapper.INSTANCE::toJobOfferOutputDto
        ).toList();
        if (jobOffers.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(outputDTOs);
    }

    @Override
    public ResponseEntity<JobOfferDetailsOutputDTO> findJobOfferById(UUID id) {
        JobOffer foundJobOffer = jobOfferService.findJobOfferById(id);
        JobOfferDetailsOutputDTO outputDTO =  JobOfferMapper.INSTANCE.toJobOfferDetailsOutputDto(foundJobOffer);
        return ResponseEntity.ok().eTag(outputDTO.obtainEtag()).body(outputDTO);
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
