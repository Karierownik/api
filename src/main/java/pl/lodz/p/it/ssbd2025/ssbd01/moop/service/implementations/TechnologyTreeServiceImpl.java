package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.TechnologyTreeProjection;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.TechnologyTreeRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.TechnologyTreeService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class TechnologyTreeServiceImpl implements TechnologyTreeService {
    private final TechnologyTreeRepository technologyTreeRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    public List<TechnologyTreeProjection> getTechnologyTree() {
        return technologyTreeRepository.findDomainHierarchy();
    }
}
