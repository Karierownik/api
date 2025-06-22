package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.preconditionfailed.PreconditionFailedException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.SpecialisationController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;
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
    private final JobOfferService jobOfferService;
    private static final String SPECIALISATION_CREATE_URL = "%s/api/specialisations/%s";

    @Override
    public ResponseEntity<List<SpecialisationOutputDTO>> getAllSpecialisations(String filter) {
        List<SpecialisationOutputDTO> specialisationOutputDTOS = specialisationService.getSpecialisations(filter)
                .stream()
                .map(SpecialisationMapper.INSTANCE::toSpecialisationOutputDTO)
                .toList();
        if (specialisationOutputDTOS.isEmpty()) return ResponseEntity.noContent().build();
        List<SpecialisationOutputDTO> enrichedDTOs = specialisationOutputDTOS.stream()
                .map(dto -> new SpecialisationOutputDTO(
                        dto.id(),
                        dto.name(),
                        dto.description(),
                        dto.domain(),
                        jobOfferService.countJobOffersForSpecialisation(dto.id()) > 0,
                        dto.modifiedAt(),
                        dto.createdAt()
                ))
                .toList();
        return ResponseEntity.ok(enrichedDTOs);
    }

    @Override
    public ResponseEntity<PageDTO<SpecialisationOutputDTO>> getAllSpecialisationsPageable(String filter, Pageable pageable) {
        Page<Specialisation> page = specialisationService.getSpecialisations(filter, pageable);
        List<SpecialisationOutputDTO> specialisationOutputDTOS = page.getContent().stream()
                .map(SpecialisationMapper.INSTANCE::toSpecialisationOutputDTO).toList();
        List<SpecialisationOutputDTO> enrichedDTOs = specialisationOutputDTOS.stream()
                .map(dto -> new SpecialisationOutputDTO(
                        dto.id(),
                        dto.name(),
                        dto.description(),
                        dto.domain(),
                        jobOfferService.countJobOffersForSpecialisation(dto.id()) > 0,
                        dto.modifiedAt(),
                        dto.createdAt()
                ))
                .toList();
        return ResponseEntity.ok(new PageDTO<>(
                enrichedDTOs,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        ));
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
        Specialisation specialisation = specialisationService.findSpecialisationById(id);
        SpecialisationOutputForUpdateDTO specialisationOutputForUpdateDTO = SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisation);
        return ResponseEntity.ok()
                .eTag(specialisationOutputForUpdateDTO.obtainEtag())
                .body(specialisationOutputForUpdateDTO);
    }

    @Override
    public ResponseEntity<SpecialisationOutputDTO> updateSpecialisation(String ifMatch, @Valid //UUID id, ID already present in DTO for
                                                                        SpecialisationUpdateDTO specialisationDTO) {
        String etag = specialisationDTO.obtainEtag();

        if (!etag.equals(ifMatch.replace("\"", ""))) {
            throw new PreconditionFailedException();
        }

        Specialisation specialisation = SpecialisationMapper.INSTANCE.toSpecialisation(specialisationDTO);
        UUID specialisationId = specialisationDTO.id();
        UUID domainId = specialisationDTO.domainId();
        Specialisation updatedSpecialisation = specialisationService.updateSpecialisation(specialisation, specialisationId, domainId);

        return ResponseEntity.ok(SpecialisationMapper.INSTANCE.toSpecialisationOutputDTO(updatedSpecialisation));

    }

    @Override
    public ResponseEntity<Void> deleteSpecialisation(UUID id) {
        specialisationService.deleteSpecialisation(id);
        return ResponseEntity.ok().build();
    }
}
