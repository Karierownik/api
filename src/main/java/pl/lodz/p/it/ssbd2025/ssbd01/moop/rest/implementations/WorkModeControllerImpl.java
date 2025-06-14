package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.EnumValueOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.WorkModeController;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.EnumValueMapper;

import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager", readOnly = true)
@MethodCallLogged
public class WorkModeControllerImpl implements WorkModeController {

    @Override
    public List<EnumValueOutputDTO> findAllWorkModes() {
        return Arrays.stream(WorkMode.values()).map(
                value -> EnumValueMapper.INSTANCE.toEnumValueOutputDTO(value.name())).toList();
    }
}
