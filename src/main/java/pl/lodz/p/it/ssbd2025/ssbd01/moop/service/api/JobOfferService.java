package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.matching.model.JobOfferWithMatchScore;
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
    List<JobOfferWithMatchScore> findJobOffersMatchingCandidate(String login);

    @PreAuthorize("permitAll()")
    List<JobOffer> getJobOffers();

    @PreAuthorize("permitAll()")
    List<JobOffer> findAllPublishedJobOffers(String filter);

    @PreAuthorize("permitAll()")
    int countJobOffersForSpecialisation(UUID specialisationId);

    @PreAuthorize("permitAll()")
    void createUnverifiedJobOffer(JobOffer jobOffer);

    @PreAuthorize("permitAll()")
    JobOffer findJobOfferById(UUID id);

    @PreAuthorize("hasRole('MODERATOR')")
    JobOffer createJobOffer(JobOffer jobOffer, Set<UUID> technologyIds, UUID specialisationId, UUID locationId, UUID companyId);

    @PreAuthorize("hasRole('MODERATOR')")
    JobOffer updateJobOffer(UUID id, JobOffer jobOffer, UUID specialisationId,
                            Set<UUID> technologyIds,
                            UUID locationId, UUID companyId);

    @PreAuthorize("hasRole('MODERATOR')")
    void deleteUnpublishedJobOffer(UUID id);

    @PreAuthorize("hasRole('MODERATOR')")
    Page<JobOffer> findUnverifiedJobOffers(String filter, Pageable pageable);

    @PreAuthorize("permitAll()")
    List<JobOffer> findAllJobOffersWithHash();

    @PreAuthorize("hasRole('MODERATOR')")
    void archiveJobOffer(UUID id);

    @PreAuthorize("hasRole('MODERATOR')")
    void publishJobOffer(UUID id);

    @PreAuthorize("permitAll()")
    void archiveJobOfferBySystem(UUID id);
}
