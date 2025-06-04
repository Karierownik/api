package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.security.access.prepost.PreAuthorize;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Domain;

import java.util.List;

public interface DomainService {

    @PreAuthorize("hasRole('MODERATOR')")
    List<Domain> getDomains(String filter);
}
