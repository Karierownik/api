package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.TechnologyController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.TechnologyService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.TechnologyMapper;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class TechnologyControllerImpl implements TechnologyController {
    private final TechnologyService technologyService;
    private static final String TECHNOLOGY_CREATE_URL = "%s/api/technologies/%s";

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
    public ResponseEntity<Void> createTechnology(TechnologyCreateDTO technologyCreateDTO) {
        Technology technology = TechnologyMapper.INSTANCE.toTechnology(technologyCreateDTO);
        Technology createdTechnology = technologyService.createTechnology(technology);
        String rootURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(TECHNOLOGY_CREATE_URL.formatted(rootURL, createdTechnology.getName()))).build();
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

    @Override
    public ResponseEntity<TechnologyOutputDTO> uploadTechnologyImage(UUID id, MultipartFile file) {
        Technology technology = technologyService.uploadTechnologyImage(id, file);
        System.out.println(technology);
        System.out.println(technology.getImageUrl());
        return ResponseEntity.ok()
                .body(TechnologyMapper.INSTANCE.toTechnologyOutputDTO(technology));
    }
}
