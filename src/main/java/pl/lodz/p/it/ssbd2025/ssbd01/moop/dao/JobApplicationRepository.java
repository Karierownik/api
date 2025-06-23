package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferShortApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface JobApplicationRepository extends Repository<JobApplication, UUID> {
    JobApplication saveAndFlush(JobApplication jobApplication);

    List<JobApplication> findAllJobApplicationsByProfile_Account_Login(String login);

    Optional<JobApplication> findJobApplicationByJobOfferIdAndProfile_Account_Login(UUID jobOfferId, String login);

    @Query("""
    SELECT new pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferShortApplicationOutputDTO(
        true,
        j.createdAt
    )
    FROM JobApplication j
    WHERE j.jobOffer.id = :jobOfferId
      AND j.profile.account.login = :login
""")
    Optional<JobOfferShortApplicationOutputDTO> findShortApplicationByJobOfferIdAndLogin(
            @Param("jobOfferId") UUID jobOfferId,
            @Param("login") String login
    );

    List<JobApplication> findAllByProfile_Account_LoginAndCreatedAtAfter(String login, LocalDateTime createdAtAfter);

    void deleteAllInBatch();

    Optional<JobApplication> findById(UUID id);
}

