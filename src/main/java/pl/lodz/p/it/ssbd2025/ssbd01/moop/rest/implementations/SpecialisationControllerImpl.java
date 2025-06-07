package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.SpecialisationController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.SpecialisationService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.SpecialisationMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class SpecialisationControllerImpl implements SpecialisationController {

    private final SpecialisationService specialisationService;
    private static final String SPECIALISATION_CREATE_URL = "%s/api/specialisations/%s";

    @Override
    public ResponseEntity<List<SpecialisationOutputDTO>> getAllSpecialisations(String filter) {
        return ResponseEntity.ok().body(
                specialisationService.getSpecialisations(filter)
                        .stream()
                        .map(SpecialisationMapper.INSTANCE::toSpecialisationOutputDTO)
                        .toList()
        );
    }

    @Override
    public ResponseEntity<Void> createSpecialisation(SpecialisationCreateDTO specialisationDTO) {
        Specialisation specialisation = SpecialisationMapper.INSTANCE.toSpecialisation(specialisationDTO);
        Specialisation createdSpecialisation = specialisationService.createSpecialisation(specialisation, specialisationDTO.domainId());
        return ResponseEntity.created(URI.create(SPECIALISATION_CREATE_URL.formatted(
                ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString(),
                URLEncoder.encode(createdSpecialisation.getName(), StandardCharsets.UTF_8))
        )).build();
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
        specialisationService.deleteSpecialisation(id);
        return ResponseEntity.ok().build();
    }
}
