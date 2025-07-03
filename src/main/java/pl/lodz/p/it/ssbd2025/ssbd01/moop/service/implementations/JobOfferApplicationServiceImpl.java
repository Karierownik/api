package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferShortApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferState;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ApplicationLimitExceededException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.JobApplicationAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.JobOfferNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.JobApplicationRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.JobOfferRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.ProfileRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferApplicationService;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.storage.StorageService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.BetterRetryable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@MethodCallLogged
@OptimisticLockHandling
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
public class JobOfferApplicationServiceImpl implements JobOfferApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final JobOfferRepository jobOfferRepository;
    private final StorageService storageService;
    private final ProfileRepository profileRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    public List<JobApplication> findJobApplicationsByAccountLogin(String login) {
        List<JobApplication> applications = jobApplicationRepository.findAllJobApplicationsByProfile_Account_Login(login);

        applications.forEach(application -> Hibernate.initialize(application.getJobOffer()));

        return applications.stream()
                .map(application -> {
                    application.setCvFilePath(storageService.getPresignedCvUrl(application.getCvFilePath()));
                    return application;
                })
                .toList();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @BetterRetryable
    public JobApplication createJobOfferApplication(String login, UUID jobOfferId, MultipartFile file) {
        JobOffer jobOffer = jobOfferRepository.findByIdAndState(jobOfferId, JobOfferState.PUBLISHED)
                .orElseThrow(JobOfferNotFoundException::new);
        Profile currentProfile = profileRepository.findProfileByAccountLogin(login)
                .orElseThrow(ProfileNotFoundException::new);
        String filePath = storageService.uploadApplicationPdfFile(file);

        List<JobApplication> jobApplications = jobApplicationRepository
                .findAllByProfile_Account_LoginAndCreatedAtAfter(login, LocalDateTime.now().minusHours(24));

        if (jobApplications.size() >= currentProfile.getApplicationLimit()) throw new ApplicationLimitExceededException();

        JobApplication jobApplication = new JobApplication(
                currentProfile,
                jobOffer,
                filePath);
        currentProfile.setModifiedAt(LocalDateTime.now());
        profileRepository.saveAndFlush(currentProfile);
        try {
            jobApplicationRepository.saveAndFlush(jobApplication);
        } catch (DataIntegrityViolationException e) {
            throw new JobApplicationAlreadyExistsException();
        }

        return jobApplication;
    }

    @Override
    public JobOfferShortApplicationOutputDTO getJobApplicationForJobOffer(String login, UUID jobOfferId) {
        return jobApplicationRepository.findShortApplicationByJobOfferIdAndLogin(jobOfferId, login)
                .orElse(new JobOfferShortApplicationOutputDTO(false, null));
    }
}
