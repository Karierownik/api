package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferHash;

import java.util.List;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface JobOfferHashRepository extends Repository<JobOfferHash, UUID> {
    List<JobOfferHash> findAll();

    boolean existsJobOfferHashByContent(String content);

    JobOfferHash save(JobOfferHash jobOfferHash);

    JobOfferHash saveAndFlush(JobOfferHash jobOfferHash);

    void deleteAllInBatch();
}
