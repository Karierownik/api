package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.preconditionfailed.PreconditionFailedException;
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
    public ResponseEntity<List<TechnologyOutputDTO>> getAllTechnologies(String filter) {
        List<TechnologyOutputDTO> technologyOutputDTOS = technologyService.getTechnologies(filter)
                .stream()
                .map((TechnologyMapper.INSTANCE::toTechnologyOutputDTO))
                .toList();
        if (technologyOutputDTOS.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(technologyOutputDTOS);
    }

    @Override
    public ResponseEntity<PageDTO<TechnologyOutputDTO>> getAllTechnologiesPageable(String filter, Pageable pageable) {
        Page<Technology> technologiesPage = technologyService.getAllTechnologiesPageable(filter, pageable);

        List<TechnologyOutputDTO> technologyOutputDTOS = technologiesPage.getContent().stream()
                .map(TechnologyMapper.INSTANCE::toTechnologyOutputDTO).toList();

        return ResponseEntity.ok(new PageDTO<>(
                technologyOutputDTOS,
                technologiesPage.getNumber(),
                technologiesPage.getSize(),
                technologiesPage.getTotalElements(),
                technologiesPage.getTotalPages(),
                technologiesPage.isLast()
        ));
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
        Technology technology = technologyService.getTechnologyById(id);
        TechnologyOutputForUpdateDTO technologyOutputForUpdateDTO = TechnologyMapper.INSTANCE.toTechnologyOutputForUpdateDTO(technology);
        return ResponseEntity.ok().eTag(technologyOutputForUpdateDTO.obtainEtag()).body(technologyOutputForUpdateDTO);
    }

    @Override
    public ResponseEntity<TechnologyOutputDTO> updateTechnology(String ifMatch, @Valid TechnologyUpdateDTO technologyUpdateDTO) {
        String etag = technologyUpdateDTO.obtainEtag();

        if (!etag.equals(ifMatch.replace("\"", ""))) {
            throw new PreconditionFailedException();
        }
        Technology technology = technologyService.updateTechnology(technologyUpdateDTO.id(), TechnologyMapper.INSTANCE.toTechnology(technologyUpdateDTO));

        return ResponseEntity.ok(TechnologyMapper.INSTANCE.toTechnologyOutputDTO(technology));
    }

    @Override
    public ResponseEntity<Void> deleteTechnology(UUID id) {
        technologyService.deleteTechnology(id);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<TechnologyOutputDTO> uploadTechnologyImage(UUID id, MultipartFile file) {
        Technology technology = technologyService.uploadTechnologyImage(id, file);
        return ResponseEntity.ok()
                .body(TechnologyMapper.INSTANCE.toTechnologyOutputDTO(technology));
    }

    @Override
    public ResponseEntity<Void> removeTechnologyImage(UUID id) {
        technologyService.removeTechnologyImage(id);
        return ResponseEntity.noContent().build();
    }
}
