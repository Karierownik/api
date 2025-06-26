package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanySignedOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop.NoFileSelectedException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.AppOptimisticLockException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.CompanyAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.CompanyNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.CompanyRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.CompanyService;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.storage.StorageService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class CompanyServiceImpl implements CompanyService {
    private final CompanyRepository companyRepository;
    private final StorageService storageService;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    public Company createCompany(Company company) {
        if (companyRepository.findByNameIgnoreCase(company.getName()).isPresent()) {
            throw new CompanyAlreadyExistsException();
        }
        try {
            return companyRepository.saveAndFlush(company);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException eCause) {
                String constraintName = eCause.getConstraintName();
                if (constraintName != null && constraintName.contains("name")) {
                    throw new CompanyAlreadyExistsException();
                }
            }
            throw e;
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    public Company updateCompany(UUID id, Company company) {
        Company companyToUpdate = companyRepository.findById(id).orElseThrow(CompanyNotFoundException::new);
        if (!companyToUpdate.equalsVersion(company)) {
            throw new AppOptimisticLockException();
        }
        companyToUpdate.setName(company.getName());
        companyToUpdate.setEmail(company.getEmail());
        try {
            return companyRepository.saveAndFlush(companyToUpdate);
        } catch (DataIntegrityViolationException e) {
            throw new CompanyAlreadyExistsException();
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    public CompanySignedOutputDTO findById(UUID id) {
        return companyRepository.findByIdProjection(id).orElseThrow(CompanyNotFoundException::new);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    public List<CompanyOutputDTO> findCompanies(String name) {
        if (name == null || name.isEmpty()) {
            return companyRepository.findAll();
        }
        return companyRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    public Page<Company> findAllCompaniesWithOffers(String name, Pageable pageable) {
        if(name == null || name.isEmpty()) return companyRepository.findAllWithOffers(pageable);
        return companyRepository.findAllWithOffersByNameContainingIgnoreCase(name, pageable);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    public Company uploadImage(UUID id, MultipartFile file) {
        Company company = companyRepository.findById(id).orElseThrow(CompanyNotFoundException::new);
        if (file == null || file.isEmpty()) {
            throw new NoFileSelectedException();
        }
        storageService.validateIsImage(file);
        if (company.getImageUrl() != null) {
            storageService.removeFile(company.getImageUrl());
        }
        company.setImageUrl(
                storageService.uploadCompanyImage(file)
        );
        companyRepository.saveAndFlush(company);
        return company;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    public void removeImage(UUID id) {
        Company company = companyRepository.findById(id).orElseThrow(CompanyNotFoundException::new);
        if (company.getImageUrl() != null) {
            storageService.removeFile(company.getImageUrl());
            company.setImageUrl(null);
            companyRepository.saveAndFlush(company);
        }
    }





}



