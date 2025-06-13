package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferState;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface JobOfferRepository extends Repository<JobOffer, UUID> {
    List<JobOffer> findAll();

    @Query("""
        SELECT j FROM JobOffer j
        LEFT JOIN FETCH j.technologies
        LEFT JOIN FETCH j.location WHERE j.id=:id
        """)
    Optional<JobOffer> findById(UUID id);

    @Query("SELECT j FROM JobOffer j LEFT JOIN FETCH j.technologies LEFT JOIN FETCH j.jobOfferHash WHERE j.title = :title")
    Optional<JobOffer> findByTitleWithTechnologiesAndJobOfferHash(String title);

    @Query(value = """
        SELECT j FROM JobOffer j
        LEFT JOIN FETCH j.technologies
         WHERE j.state = 'PUBLISHED' AND (:title is null or LOWER(j.title) LIKE LOWER(CONCAT('%', CAST(:title as string ), '%')))
        """)
    List<JobOffer> findAllPublishedByTitle(String title);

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
