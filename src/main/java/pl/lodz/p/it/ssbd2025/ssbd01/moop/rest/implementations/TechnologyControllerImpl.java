package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.TechnologyController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.TechnologyService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.TechnologyMapper;

import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
public class TechnologyControllerImpl implements TechnologyController {
    private final TechnologyService technologyService;

    @Override
    public ResponseEntity<List<TechnologyOutputDTO>> getAllTechnologies(@RequestParam(required = false) String filter) {
        return ResponseEntity.ok()
                .body(
                        technologyService.getTechnologies(filter)
                                .stream()
                                .map((TechnologyMapper.INSTANCE::toTechnologyOutputDTO))
                                .toList()
                );
    }

    @Override
    public ResponseEntity<TechnologyOutputDTO> createTechnology(TechnologyCreateDTO technologyCreateDTO) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<TechnologyOutputForUpdateDTO> getTechnologyForUpdate(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<TechnologyOutputDTO> updateTechnology(UUID id, TechnologyUpdateDTO technologyUpdateDTO) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<Void> deleteTechnology(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
