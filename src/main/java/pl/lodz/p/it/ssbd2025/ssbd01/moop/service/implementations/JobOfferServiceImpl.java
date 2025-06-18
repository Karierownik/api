package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import io.github.perplexhub.rsql.RSQLJPASupport;
import lombok.AllArgsConstructor;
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
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobOfferMapper;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager", readOnly = false)
public class JobOfferServiceImpl implements JobOfferService {

    private final JobOfferRepository jobOfferRepository;
    private final TechnologyRepository technologyRepository;
    private final SpecialisationRepository specialisationRepository;
    private final MOOPLocationRepository moopLocationRepository;
    private final CompanyRepository companyRepository;
    private final JobOfferHashRepository jobOfferHashRepository;
    private final ProfileRepository profileRepository;

    @Override
    public void applyForJobOffer(String login, UUID jobOfferId) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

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

    @Override
    public List<JobOffer> findAllPublishedJobOffers(String filter) {
        Specification<JobOffer> stateSpec = addStateSpecificationToFilter(filter, JobOfferState.PUBLISHED);
        return jobOfferRepository.findAll(stateSpec);
    }

    @Override
    public int countJobOffersForSpecialisation(UUID specialisationId) {
        return jobOfferRepository.countJobOffersBySpecialisation_Id(specialisationId);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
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

        Company company = companyRepository.findByName(jobOffer.getCompany().getName()).orElseGet(() -> {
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
                .map(technology -> technologyRepository.findByName(technology.getName())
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

    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager", readOnly = true)
    @Override
    public JobOffer findJobOfferById(UUID id) {
        return jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
    }

    @Transactional(transactionManager = "moopTransactionManager", propagation = Propagation.REQUIRES_NEW)
    @Override
    public JobOffer updateJobOffer(UUID id, JobOffer updatedFields, UUID specialisationId, Set<UUID> technologies, UUID locationId,  UUID companyId) {
        JobOffer existingJobOffer = jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);

        if (!existingJobOffer.equalsVersion(updatedFields)) {
            throw new AppOptimisticLockException();
        }

        if (specialisationId != null) {
            Specialisation specialisation = specialisationRepository.findById(specialisationId)
                    .orElseThrow(SpecialisationNotFoundException::new);
            updatedFields.setSpecialisation(specialisation);
        }

        if (technologies != null) {
            Set<Technology> updatedTechnologies = new HashSet<>();
            technologies.stream().map(technologyName ->
                            technologyRepository.findById(technologyName).orElseThrow(TechnologyNotFoundException::new))
                    .forEach(updatedTechnologies::add);
            updatedFields.setTechnologies(updatedTechnologies);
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

        JobOfferMapper.INSTANCE.updateJobOffer(updatedFields, existingJobOffer);
        return jobOfferRepository.saveAndFlush(existingJobOffer);
    }

    @Override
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
            technology.setJobOfferCount(technology.getJobOfferCount() + 1);
        }

        if (jobOffer.getExpirationDate() == null) {
            jobOffer.setExpirationDate(LocalDate.now().plusDays(30));
        }
        jobOffer.setState(JobOfferState.PUBLISHED);
        return jobOfferRepository.saveAndFlush(jobOffer);
    }

    @Override
    @Transactional(transactionManager = "moopTransactionManager", propagation = Propagation.REQUIRES_NEW)
    public void deleteUnpublishedJobOffer(UUID id) {
        JobOffer jobOffer = jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
        if (jobOffer.getState().equals(JobOfferState.PENDING)) {
            jobOfferRepository.delete(jobOffer);
            return;
        }
        throw new JobOfferHaveAlreadyBeenPublishedException();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager", readOnly = true)
    public Page<JobOffer> findUnverifiedJobOffers(String filter, Pageable pageable) {
        return jobOfferRepository.findAll(RSQLJPASupport.toSpecification(filter), pageable);
    }

    @Override
    public List<JobOffer> findAllJobOffersWithHash() {
        return jobOfferRepository.findAllByJobOfferHashIsNotNullAndIsExternalOfferIsTrue();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    public void archiveJobOffer(UUID id) {
        JobOffer jobOffer = jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
        if (jobOffer.getState().equals(JobOfferState.PENDING)) {
            throw new JobOfferPendingStateException();
        }
        if (jobOffer.getState().equals(JobOfferState.ARCHIVED)) {
            throw new JobOfferArchivedStateException();
//            return;

        }
        for (Technology tech : jobOffer.getTechnologies()) {
            tech.setJobOfferCount(tech.getJobOfferCount() - 1);
        }
        jobOffer.getTechnologies().clear();
        jobOffer.setState(JobOfferState.ARCHIVED);
        jobOfferRepository.saveAndFlush(jobOffer);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @Override
    public void publishJobOffer(UUID id) {
        JobOffer jobOffer = jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
        if (jobOffer.getState().equals(JobOfferState.ARCHIVED)) {
            throw new JobOfferArchivedStateException();
        }
        if (jobOffer.getState().equals(JobOfferState.PUBLISHED)) {
            return;
        }
        for (Technology tech : jobOffer.getTechnologies()) {
            tech.setJobOfferCount(tech.getJobOfferCount() + 1);
        }
        jobOffer.setState(JobOfferState.PUBLISHED);
        jobOfferRepository.saveAndFlush(jobOffer);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager", readOnly = false)
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    public void archiveJobOfferBySystem(UUID id) {
        jobOfferRepository.findById(id)
                .ifPresent(jobOffer -> {
                    if (!jobOffer.isExternalOffer() || jobOffer.getState().equals(JobOfferState.ARCHIVED)) {
                        return;
                    }

                    if (jobOffer.getState().equals(JobOfferState.PUBLISHED)) {
                        jobOffer.getTechnologies().forEach(technology ->
                                technology.setJobOfferCount(technology.getJobOfferCount() - 1)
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
