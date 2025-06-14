package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;


import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.EnumValueOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.EmploymentTypeController;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.EnumValueMapper;

import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager", readOnly = true)
@MethodCallLogged
public class EmploymentTypeControllerImpl implements EmploymentTypeController {

    @Override
    public List<EnumValueOutputDTO> findAllEmploymentTypes() {
        return Arrays.stream(EmploymentType.values()).map(value ->
                EnumValueMapper.INSTANCE.toEnumValueOutputDTO(value.name())).toList();
    }
}
