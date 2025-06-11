package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@MethodCallLogged
public interface JobOfferService {

    @PreAuthorize("hasRole('CANDIDATE')")
    void applyForJobOffer(String login, UUID jobOfferId);

    @PreAuthorize("hasRole('CANDIDATE')")
    List<JobOffer> getJobOffersMatchingCandidate(String login);

    @PreAuthorize("permitAll()")
    List<JobOffer> getJobOffers();

    @PreAuthorize("permitAll()")
    List<JobOffer> findAllPublishedJobOffers(String title);

    @PreAuthorize("permitAll()")
    void createUnverifiedJobOffer(JobOffer jobOffer);

    @PreAuthorize("permitAll()")
    JobOffer findJobOfferById(UUID id);

    @PreAuthorize("hasRole('MODERATOR')")
    JobOffer createJobOffer(JobOffer jobOffer, Set<UUID> technologyIds, UUID specialisationId, UUID locationId, UUID companyId);

    @PreAuthorize("hasRole('MODERATOR')")
    JobOffer updateJobOffer(JobOffer jobOffer);

    @PreAuthorize("hasRole('MODERATOR')")
    void deleteUnpublishedJobOffer(UUID id);

    @PreAuthorize("hasRole('MODERATOR')")
    List<JobOffer> findUnverifiedJobOffers();

    @PreAuthorize("permitAll()")
    List<JobOffer> findAllJobOffersWithHash();

    @PreAuthorize("hasRole('MODERATOR')")
    void archiveJobOffer(UUID id);


}
