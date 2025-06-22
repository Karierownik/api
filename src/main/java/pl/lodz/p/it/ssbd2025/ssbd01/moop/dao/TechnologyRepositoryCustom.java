package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

public interface TechnologyRepositoryCustom {
    Page<Technology> findTechnologiesGroupedBySpecialisations(String filter, Pageable pageable);
}
