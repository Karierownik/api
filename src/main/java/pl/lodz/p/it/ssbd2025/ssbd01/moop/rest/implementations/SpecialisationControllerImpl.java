package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import org.springframework.http.ResponseEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.SpecialisationController;

import java.util.List;
import java.util.UUID;

public class SpecialisationControllerImpl implements SpecialisationController {
    @Override
    public ResponseEntity<List<SpecialisationOutputDTO>> getAllSpecialisations() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<SpecialisationOutputDTO> createSpecialisation(SpecialisationCreateDTO specialisationDTO) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<SpecialisationOutputForUpdateDTO> getSpecialisationForUpdate(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<SpecialisationOutputDTO> updateSpecialisation(UUID id, SpecialisationUpdateDTO specialisationDTO) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ResponseEntity<Void> deleteSpecialisation(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
