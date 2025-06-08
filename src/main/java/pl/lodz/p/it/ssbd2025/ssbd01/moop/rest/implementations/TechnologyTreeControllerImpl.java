package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.tree.TreeDomainDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.TechnologyTreeController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.TechnologyTreeService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.TechnologyTreeMapper;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager", readOnly = true)
@MethodCallLogged
public class TechnologyTreeControllerImpl implements TechnologyTreeController {
    private final TechnologyTreeService technologyTreeService;

    @Override
    public ResponseEntity<List<TreeDomainDTO>> getTree() {
        return ResponseEntity.ok(
                TechnologyTreeMapper.INSTANCE.toDomainHierarchy(
                        technologyTreeService.getTechnologyTree()
                )
        );
    }
}
