package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Domain;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.DomainRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.DomainService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
public class DomainServiceImpl implements DomainService {

    private final DomainRepository domainRepository;

    @Override
    public List<Domain> getDomains(String filter) {
        if (filter == null || filter.isEmpty()) {
            return domainRepository.findAll();
        }
        return domainRepository.findByNameContainingIgnoreCase(filter);
    }
}