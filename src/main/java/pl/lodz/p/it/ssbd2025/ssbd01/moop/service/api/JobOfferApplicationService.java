package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferShortApplicationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;

import java.util.List;
import java.util.UUID;

public interface JobOfferApplicationService {

    @PreAuthorize("hasRole('CANDIDATE')")
    List<JobApplication> findJobApplicationsByAccountLogin(String login);

    @PreAuthorize("hasRole('CANDIDATE')")
    JobApplication createJobOfferApplication(String login, UUID jobOfferId, MultipartFile file);

    @PreAuthorize("hasRole('CANDIDATE')")
    JobOfferShortApplicationOutputDTO getJobApplicationForJobOffer(String login, UUID jobOfferId);
}
