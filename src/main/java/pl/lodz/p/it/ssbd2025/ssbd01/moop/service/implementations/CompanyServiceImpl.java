package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.CompanyAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.CompanyRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.CompanyService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;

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
}
