package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

import java.util.List;
import java.util.UUID;

@Service
public interface TechnologyService {

    @PreAuthorize("permitAll()")
    List<Technology> getTechnologies(String filter);

    @PreAuthorize("permitAll()")
    Page<Technology> getAllTechnologiesPageable(String filter, Pageable pageable);

    @PreAuthorize("permitAll()")
    TechnologyOutputForUpdateDTO getTechnologyById(UUID id);



    @PreAuthorize("hasRole('MODERATOR')")
    Technology createTechnology(Technology technology);

    @PreAuthorize("hasRole('MODERATOR')")
    Technology updateTechnology(UUID id, Technology technology);

    @PreAuthorize("hasRole('MODERATOR')")
    void deleteTechnology(UUID id);

    @PreAuthorize("hasRole('MODERATOR')")
    Technology uploadTechnologyImage(UUID id, MultipartFile file);

    @PreAuthorize("hasRole('MODERATOR')")
    void removeTechnologyImage(UUID id);

}
