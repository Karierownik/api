package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferDetailsOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.*;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobOfferMapper;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class JobOfferControllerImpl implements JobOfferController {

    private static final String JOB_OFFER_CREATE_URL = "%s/api/job-offers/%s";
    private final JobOfferService jobOfferService;

    @Override
    public ResponseEntity<Void> applyForJobOffer() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<List<JobOfferWithMatchScoreOutputDTO>> findMatchingJobOffers(String login) {
        return ResponseEntity.ok(
                jobOfferService.findJobOffersMatchingCandidate(login)
                        .stream()
                        .map(JobOfferMapper.INSTANCE::toJobOfferWithMatchScore)
                        .toList());
    }

    @Override
    public ResponseEntity<List<JobOfferOutputDTO>> findAllPublishedJobOffers(String filter) {
        List<JobOffer> jobOffers = jobOfferService.findAllPublishedJobOffers(filter);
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
    public ResponseEntity<Void> createJobOffer(JobOfferCreateDTO jobOfferCreateDTO) {
        JobOffer jobOffer = JobOfferMapper.INSTANCE.toJobOffer(jobOfferCreateDTO);
        JobOffer createdJobOffer = jobOfferService.createJobOffer(jobOffer,
                jobOfferCreateDTO.technologyIds(),
                jobOfferCreateDTO.specialisationId(),
                jobOfferCreateDTO.locationId(),
                jobOfferCreateDTO.companyId());
        String rootURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(JOB_OFFER_CREATE_URL.formatted(rootURL, createdJobOffer.getId()))).build();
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
    public ResponseEntity<List<JobOfferOutputDTO>> findUnverifiedJobOffers() {
        return ResponseEntity.ok(jobOfferService.findUnverifiedJobOffers().stream().map(JobOfferMapper.INSTANCE::toJobOfferOutputDto).toList());
    }

    @Override
    public ResponseEntity<Void> archiveJobOffer(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
