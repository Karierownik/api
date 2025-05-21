package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.security.access.prepost.PreAuthorize;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;

import java.util.List;

public interface JobOfferApplicationService {
    @PreAuthorize("hasRole('CANDIDATE')")
    List<JobOffer> getJobOffersForUser(String login);
}
