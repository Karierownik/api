package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.domain.DomainOutputDTO;

import java.util.List;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/domains")
public interface DomainController {

    //MOOP-19
    @PreAuthorize("permitAll()")
    @GetMapping(path = "all", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<DomainOutputDTO>> getAllTechnologies(@RequestParam(required = false) String filter);
}
