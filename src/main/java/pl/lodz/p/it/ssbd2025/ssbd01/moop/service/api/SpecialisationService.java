package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;

import java.util.List;
import java.util.UUID;

@Service
public interface SpecialisationService {

    @PreAuthorize("permitAll()")
    List<Specialisation> getSpecialisations(String filter);

    @PreAuthorize("permitAll()")
    Page<Specialisation> getSpecialisations(String filter, Pageable pageable);

    @PreAuthorize("permitAll()")
    SpecialisationOutputForUpdateDTO findSpecialisationById(UUID id);

    @PreAuthorize("permitAll()")
    Specialisation findSpecialisationByName(String name);

    @PreAuthorize("hasRole('MODERATOR')")
    Specialisation createSpecialisation(Specialisation specialisation, UUID domainId);

    @PreAuthorize("hasRole('MODERATOR')")
    Specialisation updateSpecialisation(Specialisation specialisation, UUID specialisationId ,UUID domainId);

    @PreAuthorize("hasRole('MODERATOR')")
    void deleteSpecialisation(UUID id);
}
