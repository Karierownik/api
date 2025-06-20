package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferState;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface JobOfferRepository extends Repository<JobOffer, UUID>, JpaSpecificationExecutor<JobOffer>, PagingAndSortingRepository<JobOffer, UUID> {
    List<JobOffer> findAll();

    Page<JobOffer> findAll(Pageable pageable);

    Optional<JobOffer> findById(UUID id);

    Optional<JobOffer> findByIdAndStateIsNot(UUID id, JobOfferState state);

    Optional<JobOffer> findByIdAndState(UUID id, JobOfferState state);

    @Query("SELECT j FROM JobOffer j LEFT JOIN FETCH j.technologies LEFT JOIN FETCH j.jobOfferHash WHERE j.title = :title")
    Optional<JobOffer> findByTitleWithTechnologiesAndJobOfferHash(String title);

    @EntityGraph(attributePaths = {"jobOfferHash"})
    List<JobOffer> findAllByJobOfferHashIsNotNullAndIsExternalOfferIsTrue();

    JobOffer save(JobOffer jobOffer);

    JobOffer saveAndFlush(JobOffer jobOffer);

    void delete(JobOffer jobOffer);

    <S extends JobOffer> List<S> saveAllAndFlush(Iterable<S> entities);

    void deleteAllInBatch();

    int countJobOffersBySpecialisation_Id(UUID id);

    int countJobOffersByTechnologies_Id(UUID id);

    List<JobOffer> findAllByState(JobOfferState jobOfferState);

    Optional<JobOffer> findByJobOfferHashContent(String content);


}
