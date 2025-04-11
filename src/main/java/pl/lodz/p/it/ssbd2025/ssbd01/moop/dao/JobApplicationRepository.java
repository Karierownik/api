package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;

import java.util.List;
import java.util.UUID;

public interface JobApplicationRepository extends JpaRepository<JobApplication, UUID> {
    List<JobApplication> findJobApplicationsByAccountLogin(String login);
    List<JobApplication> findJobApplicationsByAccountId(UUID id);
    List<JobApplication> findJobApplicationsByJobOfferId(UUID id);
}

