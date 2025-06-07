package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;

import java.util.List;
import java.util.UUID;

@Service
public interface CompanyService {

    @PreAuthorize("hasRole('MODERATOR')")
    Company createCompany(Company company);

    @PreAuthorize("hasRole('MODERATOR')")
    Company updateCompany(UUID id, Company company);

    @PreAuthorize("hasRole('MODERATOR')")
    Company findById(UUID id);

    @PreAuthorize("permitAll()")
    List<Company> findCompanies(String filter);
}
