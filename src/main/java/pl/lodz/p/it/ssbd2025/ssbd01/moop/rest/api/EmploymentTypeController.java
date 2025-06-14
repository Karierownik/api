package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.EnumValueOutputDTO;

import java.util.List;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT+ "/employment-types")
public interface EmploymentTypeController {

     @GetMapping
     @PreAuthorize("permitAll()")
     List<EnumValueOutputDTO> findAllEmploymentTypes();
}
