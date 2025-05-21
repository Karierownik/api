package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import org.springframework.http.ResponseEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.TechnologyController;

import java.util.List;
import java.util.UUID;

public class TechnologyControllerImpl implements TechnologyController {
    @Override
    public ResponseEntity<List<TechnologyOutputDTO>> getAllTechnologies() {
        throw new UnsupportedOperationException("Not supported yet.");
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
