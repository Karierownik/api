package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.CompanyController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.CompanyService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.CompanyMapper;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class CompanyControllerImpl implements CompanyController {
    private final CompanyService companyService;
    private static final String COMPANY_CREATE_URL = "%s/api/profiles/%s";

    @Override
    public ResponseEntity<Void> createCompany(CompanyCreateDTO companyCreateDTO) {
        Company company = companyService.createCompany(
                CompanyMapper.INSTANCE.toCompany(companyCreateDTO)
        );
        String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(COMPANY_CREATE_URL.formatted(rootUrl, company.getId()))).build();
    }
}
