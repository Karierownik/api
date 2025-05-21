package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;

import java.util.List;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface JobApplicationRepository extends Repository<JobApplication, UUID> {
    List<JobApplication> findJobApplicationsByAccountLogin(String login);
    List<JobApplication> findJobApplicationsByAccountId(UUID id);
    List<JobApplication> findJobApplicationsByJobOfferId(UUID id);

    JobApplication saveAndFlush(JobApplication jobApplication);
}

