package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.AppOptimisticLockException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.CompanyAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.CompanyNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.CompanyRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.CompanyService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
public class CompanyServiceImpl implements CompanyService {
    private final CompanyRepository companyRepository;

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
    public Company findById(UUID id) {
        return companyRepository.findById(id).orElseThrow(CompanyNotFoundException::new);
    }

    @Override
    public List<Company> findCompanies(String filter) {
        if (filter == null || filter.isEmpty()) {
            return companyRepository.findAll();
        }
        return companyRepository.findByNameContainingIgnoreCase(filter);
    }
}
