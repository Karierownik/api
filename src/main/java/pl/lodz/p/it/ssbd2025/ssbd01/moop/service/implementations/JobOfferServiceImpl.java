package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import io.github.perplexhub.rsql.RSQLJPASupport;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.AppOptimisticLockException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.*;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.matching.model.JobOfferWithMatchScore;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.formatters.LocationFormatter;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.hash.JobOfferHashGenerator;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.BetterRetryable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobOfferMapper;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.JOB_OFFER_EXPIRATION_DAYS;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager", readOnly = false)
@MethodCallLogged
public class JobOfferServiceImpl implements JobOfferService {

    private final JobOfferRepository jobOfferRepository;
    private final TechnologyRepository technologyRepository;
    private final SpecialisationRepository specialisationRepository;
    private final MOOPLocationRepository moopLocationRepository;
    private final CompanyRepository companyRepository;
    private final JobOfferHashRepository jobOfferHashRepository;
    private final ProfileRepository profileRepository;


    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public List<JobOfferWithMatchScore> findJobOffersMatchingCandidate(String login) {
        Profile profile = profileRepository.findProfileByAccountLogin(login).orElseThrow(ProfileNotFoundException::new);

        return jobOfferRepository.findAllByState(JobOfferState.PUBLISHED)
                .stream()
                .map(jobOffer -> new JobOfferWithMatchScore(jobOffer, profile))
                .filter(jobOfferWithMatchScore -> jobOfferWithMatchScore.getMatchScore() >= 40)
                .sorted(Collections.reverseOrder())
                .limit(5)
                .toList();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public List<JobOffer> getJobOffers() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    private Specification<JobOffer> addStateSpecificationToFilter(String filter, JobOfferState state) {
        Specification<JobOffer> stateSpec = (root, query, cb) ->
                cb.equal(root.get("state"), state);
        Specification<JobOffer> filterSpec = RSQLJPASupport.toSpecification(filter);
        return Specification.where(stateSpec).and(filterSpec);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public List<JobOffer> findAllPublishedJobOffers(String filter) {
        Specification<JobOffer> stateSpec = addStateSpecificationToFilter(filter, JobOfferState.PUBLISHED);
        return jobOfferRepository.findAll(stateSpec);
    }

    @Override
    public Page<Location> findAllLocations(String name, Pageable pageable) {
        if (name == null || name.isEmpty()) {
            return moopLocationRepository.findAllWithOffers(pageable);
        }
        return moopLocationRepository.findAllByNameWithOffersContainingIgnoreCase(name, pageable);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public int countJobOffersForSpecialisation(UUID specialisationId) {
        return jobOfferRepository.countJobOffersBySpecialisation_Id(specialisationId);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    @Retryable(
            retryFor = {TechnologyNameAlreadyExistsException.class, CompanyAlreadyExistsException.class, ProfileLocationAlreadyExistsException.class},
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    public void createUnverifiedJobOffer(JobOffer jobOffer) {
        String hashContent = JobOfferHashGenerator.generateHash(jobOffer.getTitle(), jobOffer.getContent());
        if (jobOfferHashRepository.existsJobOfferHashByContent(hashContent)) {
            throw new DuplicatedJobOfferException();
        }
        if (jobOffer.getLocation() != null) {
            String unifiedLocationName = LocationFormatter.unifyLocationName(jobOffer.getLocation().getName());
            Location location = moopLocationRepository.findByName(unifiedLocationName)
                    .orElseGet(() -> {
                        Location newLocation = new Location(unifiedLocationName);
                        // should throw DataIntegrityViolationException if name already exists
                        try {
                            return moopLocationRepository.saveAndFlush(newLocation);
                        } catch (DataIntegrityViolationException e) {
                            throw new ProfileLocationAlreadyExistsException();
                        }

                    });
            jobOffer.setLocation(location);
        }

        Company company = companyRepository.findByNameIgnoreCase(jobOffer.getCompany().getName()).orElseGet(() -> {
            Company newCompany = new Company();
            newCompany.setName(jobOffer.getCompany().getName());
            // should throw DataIntegrityViolationException if name already exists
            try {
                return companyRepository.saveAndFlush(newCompany);
            } catch (DataIntegrityViolationException e) {
                throw new CompanyAlreadyExistsException();
            }
        });

        jobOffer.setTechnologies(jobOffer.getTechnologies().stream()
                .map(technology -> technologyRepository.findByNameIgnoreCase(technology.getName())
                        .orElseGet(() -> {
                            Technology newTechnology = new Technology();
                            newTechnology.setName(technology.getName());
                            newTechnology.setDescription(technology.getDescription());
                            try {
                                return technologyRepository.saveAndFlush(newTechnology);
                            } catch (DataIntegrityViolationException e) {
                                throw new TechnologyNameAlreadyExistsException();
                            }
                        }))
                .collect(Collectors.toSet()));


        jobOffer.setSpecialisation(
                specialisationRepository.findFirstByOrderByIdAsc().orElseThrow(SpecialisationNotFoundException::new)
        );
        jobOffer.setCompany(company);
        JobOfferHash jobOfferHash = new JobOfferHash();
        jobOfferHash.setContent(hashContent);
        jobOffer.setJobOfferHash(
                jobOfferHashRepository.save(jobOfferHash)
        );
        jobOffer.setState(JobOfferState.PENDING);
        jobOffer.setExternalOffer(true);
        jobOfferRepository.saveAndFlush(jobOffer);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public JobOffer findJobOfferById(UUID id) {
        return jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public JobOffer findPublishedJobOfferById(UUID id) {
        return jobOfferRepository.findByIdAndState(id, JobOfferState.PUBLISHED).orElseThrow(JobOfferNotFoundException::new);
    }

    @Transactional(transactionManager = "moopTransactionManager", propagation = Propagation.REQUIRES_NEW)
    @Override
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @BetterRetryable
    public JobOffer updateJobOffer(UUID id, JobOffer updatedFields, UUID specialisationId, Set<UUID> technologies, UUID locationId,  UUID companyId) {
        JobOffer existingJobOffer = jobOfferRepository.findByIdAndStateIsNot(id, JobOfferState.ARCHIVED).orElseThrow(JobOfferNotFoundException::new);

        if (!existingJobOffer.equalsVersion(updatedFields)) {
            throw new AppOptimisticLockException();
        }

        if (specialisationId != null) {
            Specialisation specialisation = specialisationRepository.findById(specialisationId)
                    .orElseThrow(SpecialisationNotFoundException::new);
            updatedFields.setSpecialisation(specialisation);
        }

        if (companyId != null) {
            Company company = companyRepository.findById(companyId)
                    .orElseThrow(CompanyNotFoundException::new);
            updatedFields.setCompany(company);
        }

        if (locationId != null) {
            Location location = moopLocationRepository.findById(locationId)
                    .orElseThrow(LocationNotFoundException::new);
            updatedFields.setLocation(location);
        }

        if (technologies != null) {
            Set<Technology> updatedTechnologies = new HashSet<>();
            technologies.stream().map(technologyName ->
                            technologyRepository.findById(technologyName).orElseThrow(TechnologyNotFoundException::new))
                    .forEach(updatedTechnologies::add);
            updatedFields.setTechnologies(updatedTechnologies);

            // logic for published offer
            if (existingJobOffer.getState().equals(JobOfferState.PUBLISHED)) {
                // increment in each new technology
                Set<Technology> addedTechnologies = updatedFields.getTechnologies().stream()
                        .filter(technology -> !existingJobOffer.getTechnologies().contains(technology))
                        .map(technology -> {
                            technology.incrementJobOfferCount();
                            return technology;
                        }).collect(Collectors.toSet());
                // decrement in each removed technology
                Set<Technology> removedTechnologies = existingJobOffer.getTechnologies().stream()
                        .filter(technology -> !updatedFields.getTechnologies().contains(technology))
                        .map(technology -> {
                            technology.decrementJobOfferCount();
                            return technology;
                        }).collect(Collectors.toSet());
                addedTechnologies.addAll(removedTechnologies);
                technologyRepository.saveAllAndFlush(addedTechnologies);
            }
        }

        JobOfferMapper.INSTANCE.updateJobOffer(updatedFields, existingJobOffer);
        return jobOfferRepository.saveAndFlush(existingJobOffer);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @BetterRetryable
    public JobOffer createJobOffer(JobOffer jobOffer, Set<UUID> technologyIds, UUID specialisationId, UUID locationId, UUID companyId) {

        String hashContent = JobOfferHashGenerator.generateHash(jobOffer.getTitle(), jobOffer.getContent());
        if (jobOfferHashRepository.existsJobOfferHashByContent(hashContent)) {
            throw new DuplicatedJobOfferException();
        }
        JobOfferHash jobOfferHash = new JobOfferHash();
        jobOfferHash.setContent(hashContent);
        jobOffer.setJobOfferHash(jobOfferHash);

        Specialisation specialisation = specialisationRepository.findById(specialisationId).orElseThrow(SpecialisationNotFoundException::new);
        jobOffer.setSpecialisation(specialisation);
        Company company = companyRepository.findById(companyId).orElseThrow(CompanyNotFoundException::new);
        jobOffer.setCompany(company);

        if (locationId != null) {
            Location location = moopLocationRepository.findById(locationId).orElseThrow(LocationNotFoundException::new);
            jobOffer.setLocation(location);
        }

        for (UUID technologyId : technologyIds) {
            Technology technology = technologyRepository.findById(technologyId)
                    .orElseThrow(TechnologyNotFoundException::new);
            jobOffer.getTechnologies().add(technology);
            technology.incrementJobOfferCount();
        }

        if (jobOffer.getExpirationDate() == null) {
            jobOffer.setExpirationDate(LocalDate.now().plusDays(JOB_OFFER_EXPIRATION_DAYS));
        }
        jobOffer.setState(JobOfferState.PUBLISHED);
        return jobOfferRepository.saveAndFlush(jobOffer);
    }

    @Transactional(transactionManager = "moopTransactionManager", readOnly = false, propagation = Propagation.REQUIRES_NEW)
    @Override
    public void deleteUnpublishedJobOffer(UUID id) {
        JobOffer jobOffer = jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
        if (jobOffer.getState().equals(JobOfferState.PENDING)) {
            jobOfferRepository.delete(jobOffer);
            return;
        }
        throw new JobOfferHaveAlreadyBeenPublishedException();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public Page<JobOffer> findJobOffersByStatus(String filter, Pageable pageable) {
        return jobOfferRepository.findAll(RSQLJPASupport.toSpecification(filter), pageable);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public List<JobOffer> findAllJobOffersWithHash() {
        return jobOfferRepository.findAllByJobOfferHashIsNotNullAndIsExternalOfferIsTrue();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @BetterRetryable
    public void archiveJobOffer(UUID id) {
        JobOffer jobOffer = jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
        if (jobOffer.getState().equals(JobOfferState.PENDING)) {
            throw new JobOfferPendingStateException();
        }
        if (jobOffer.getState().equals(JobOfferState.ARCHIVED)) {
            throw new JobOfferArchivedStateException();
        }
        for (Technology tech : jobOffer.getTechnologies()) {
            tech.decrementJobOfferCount();
        }
        jobOffer.getTechnologies().clear();
        jobOffer.setState(JobOfferState.ARCHIVED);
        jobOfferRepository.saveAndFlush(jobOffer);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @BetterRetryable
    public void publishJobOffer(UUID id) {
        JobOffer jobOffer = jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
        if (jobOffer.getState().equals(JobOfferState.ARCHIVED)) {
            throw new JobOfferArchivedStateException();
        }
        if (jobOffer.getState().equals(JobOfferState.PUBLISHED)) {
            throw new JobOfferPublishedStateException();
        }
        if (jobOffer.getTechnologies().isEmpty()) {
            throw new NoTechnologiesInJobOfferException();
        }
        for (Technology tech : jobOffer.getTechnologies()) {
            tech.incrementJobOfferCount();
        }
        jobOffer.setState(JobOfferState.PUBLISHED);
        jobOfferRepository.saveAndFlush(jobOffer);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @BetterRetryable
    public void archiveJobOfferBySystem(UUID id) {
        jobOfferRepository.findById(id)
                .ifPresent(jobOffer -> {
                    if (!jobOffer.isExternalOffer() || jobOffer.getState().equals(JobOfferState.ARCHIVED)) {
                        return;
                    }

                    if (jobOffer.getState().equals(JobOfferState.PUBLISHED)) {
                        jobOffer.getTechnologies().forEach(
                                Technology::decrementJobOfferCount
                        );
                        jobOffer.getTechnologies().clear();
                        jobOffer.setState(JobOfferState.ARCHIVED);
                        jobOfferRepository.saveAndFlush(jobOffer);
                        return;
                    }

                    if (jobOffer.getState().equals(JobOfferState.PENDING)) {
                        jobOfferRepository.delete(jobOffer);
                    }
                });
    }
}
