package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTOWithLinks;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LocationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.*;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.preconditionfailed.PreconditionFailedException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.SpecialisationService;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.TechnologyService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobOfferMapper;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.LocationMapper;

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
    private final SpecialisationService specialisationService;
    private final TechnologyService technologyService;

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
        JobOfferDetailsOutputDTO outputDTO = JobOfferMapper.INSTANCE.toJobOfferDetailsOutputDto(foundJobOffer);
        return ResponseEntity.ok().eTag(outputDTO.obtainEtag()).body(outputDTO);
    }

    @Override
    public ResponseEntity<JobOfferDetailsOutputDTO> findPublishedJobOfferById(UUID id) {
        JobOffer foundJobOffer = jobOfferService.findPublishedJobOfferById(id);
        JobOfferDetailsOutputDTO outputDTO = JobOfferMapper.INSTANCE.toJobOfferDetailsOutputDto(foundJobOffer);
        return ResponseEntity.ok().eTag(outputDTO.obtainEtag()).body(outputDTO);
    }

    @Override
    public ResponseEntity<PageDTO<LocationOutputDTO>> findAllLocations(String name, Pageable pageable) {
        Page<Location> locationsPage = jobOfferService.findAllLocations(name, pageable);
        List<LocationOutputDTO> locationOutputDTOS = locationsPage.getContent().stream()
                .map(LocationMapper.INSTANCE::toLocationOutputDTO)
                .toList();
        return ResponseEntity.ok(new PageDTO<>(
                locationOutputDTOS,
                locationsPage.getNumber(),
                locationsPage.getSize(),
                locationsPage.getTotalElements(),
                locationsPage.getTotalPages(),
                locationsPage.isLast()
        ));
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
    public ResponseEntity<JobOfferDetailsOutputDTO> updateJobOffer(String ifMatch,
                                                            JobOfferUpdateDTO jobOfferUpdateDTO) {
        String etag = jobOfferUpdateDTO.obtainEtag();
        if (!etag.equals(ifMatch.replace("\"", ""))) {
            throw new PreconditionFailedException();
        }

        JobOffer updatedFields = JobOfferMapper.INSTANCE.toJobOffer(jobOfferUpdateDTO);

        JobOffer updatedJobOffer = jobOfferService.updateJobOffer(
                jobOfferUpdateDTO.id(),
                updatedFields,
                jobOfferUpdateDTO.specialisationId(),
                jobOfferUpdateDTO.technologyIds(),
                jobOfferUpdateDTO.locationId(),
                jobOfferUpdateDTO.companyId()
        );
        JobOfferDetailsOutputDTO outputDTO = JobOfferMapper.INSTANCE.toJobOfferDetailsOutputDto(updatedJobOffer);
        return ResponseEntity.ok(outputDTO);
    }

    @Override
    public ResponseEntity<Void> publishJobOffer(UUID id) {
        jobOfferService.publishJobOffer(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> deleteJobOffer(UUID id) {
        jobOfferService.deleteUnpublishedJobOffer(id);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<PageDTOWithLinks<JobOfferOutputDTO>> findAllJobOffers(String filter, Pageable pageable, HttpServletRequest request) {
        Page<JobOffer> jobOfferPage = jobOfferService.findAllJobOffers(filter, pageable);
        return ResponseEntity.ok(JobOfferMapper.INSTANCE.toPageResponse(jobOfferPage, request));
    }

    @Override
    public ResponseEntity<Void> archiveJobOffer(UUID id) {
        jobOfferService.archiveJobOffer(id);
        return ResponseEntity.ok().build();
    }
}
