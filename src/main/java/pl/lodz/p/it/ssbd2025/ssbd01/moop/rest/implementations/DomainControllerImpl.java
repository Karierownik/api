package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.domain.DomainOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.DomainController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.DomainService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.DomainMapper;

import java.util.List;

import static java.util.stream.Collectors.toList;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager", readOnly = true)
@MethodCallLogged
public class DomainControllerImpl implements DomainController {

    private final DomainService domainService;

    @Override
    public ResponseEntity<List<DomainOutputDTO>> getAllTechnologies(String filter) {
        return ResponseEntity.ok().body(
                domainService.getDomains(filter)
                        .stream()
                        .map(DomainMapper.INSTANCE::toDomainOutputDTO)
                        .collect(toList())
        );
    }
}
