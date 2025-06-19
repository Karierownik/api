package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferShortApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop.NoFileSelectedException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.JobApplicationNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferApplicationController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferApplicationService;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.storage.StorageService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobApplicationMapper;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@MethodCallLogged
@Transactional(propagation = Propagation.NEVER, readOnly = true, transactionManager = "moopTransactionManager")
public class JobOfferApplicationControllerImpl implements JobOfferApplicationController {

    public static final String JOB_OFFER_APPLICATION_CREATE_URL = "%s/api/job-offer-applications/%s";

    private final JobOfferApplicationService jobOfferApplicationService;
    private final StorageService storageService;

    @Override
    public ResponseEntity<List<JobOfferApplicationOutputDTO>> findMyJobOfferApplications(String login) {
        return ResponseEntity.ok(jobOfferApplicationService.findJobApplicationsByAccountLogin(login).stream().map(JobApplicationMapper.INSTANCE::toJobOfferApplicationOutputDTO).toList());
    }

    @Override
    public ResponseEntity<JobOfferShortApplicationOutputDTO> findMyApplicationByJobOfferId(UUID id, String login) {
        JobOfferShortApplicationOutputDTO outputDTO;
        try {
            JobApplication jobApplication = jobOfferApplicationService.getJobApplicationForJobOffer(login, id);
            outputDTO = JobApplicationMapper.INSTANCE.toJobOfferShortApplicationOutputDTO(jobApplication, true);
        } catch (JobApplicationNotFoundException e) {
            outputDTO = new JobOfferShortApplicationOutputDTO(false, null);
        }
        return ResponseEntity.ok(outputDTO);
    }

    @Override
    public ResponseEntity<Void> createJobOfferApplication(UUID jobOfferId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new NoFileSelectedException();
        }
        storageService.validateIsPDf(file);
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        JobApplication createdApplication = jobOfferApplicationService.createJobOfferApplication(login, jobOfferId, file);
        String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(JOB_OFFER_APPLICATION_CREATE_URL.formatted(rootUrl, createdApplication.getId()))).build();
    }
}
