package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanySignedOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.preconditionfailed.PreconditionFailedException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.CompanyController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.CompanyService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.CompanyMapper;

import java.net.URI;
import java.util.List;
import java.util.UUID;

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

    @Override
    public ResponseEntity<CompanySignedOutputDTO> findSignedCompany(UUID id) {
        CompanySignedOutputDTO companySignedOutputDTO = CompanyMapper.INSTANCE.toCompanySignedOutputDTO(companyService.findById(id));
        return ResponseEntity.ok().eTag(companySignedOutputDTO.obtainEtag()).body(companySignedOutputDTO);
    }

    @Override
    public ResponseEntity<List<CompanyOutputDTO>> findAll(String filter) {
        List<CompanyOutputDTO> companyOutputDTOS = companyService.findCompanies(filter)
                .stream().map(CompanyMapper.INSTANCE::toCompanyOutputDTO).toList();
        if (companyOutputDTOS.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(companyOutputDTOS);
    }

    @Override
    public ResponseEntity<PageDTO<CompanyOutputDTO>> findAllPageable(String filter, Pageable pageable) {
        Page<Company> page = companyService.findAllCompaniesWithOffers(filter, pageable);
        List<CompanyOutputDTO> companyOutputDTOS = page.getContent().stream().map(CompanyMapper.INSTANCE::toCompanyOutputDTO).toList();
        return ResponseEntity.ok().body(
                new PageDTO<>(
                        companyOutputDTOS,
                        page.getNumber(),
                        page.getSize(),
                        page.getTotalElements(),
                        page.getTotalPages(),
                        page.isLast()
                ));
    }

    @Override
    public ResponseEntity<Void> updateCompany(UUID id, String ifMatch, CompanyUpdateDTO companyUpdateDTO) {
        if (!companyUpdateDTO.obtainEtag().equals(ifMatch.replace("\"", ""))) {
            throw new PreconditionFailedException();
        }

        companyService.updateCompany(
                id,
                CompanyMapper.INSTANCE.toCompany(companyUpdateDTO)
        );
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<CompanyOutputDTO> uploadCompanyImage(UUID id, MultipartFile file) {

        Company company = companyService.uploadImage(id, file);
        return ResponseEntity.ok()
                .body(CompanyMapper.INSTANCE.toCompanyOutputDTO(company));
    }

    @Override
    public ResponseEntity<Void> removeCompanyImage(UUID id) {
        companyService.removeImage(id);
        return ResponseEntity.noContent().build();
    }
}
