package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanySignedOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyOutputDTO;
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
    CompanySignedOutputDTO findById(UUID id);

    @PreAuthorize("permitAll()")
    List<CompanyOutputDTO> findCompanies(String name);

    @PreAuthorize("permitAll()")
    Page<Company> findAllCompaniesWithOffers(String name, Pageable pageable);

    @PreAuthorize("hasRole('MODERATOR')")
    Company uploadImage(UUID id, MultipartFile file);

    @PreAuthorize("hasRole('MODERATOR')")
    void removeImage(UUID id);

}
