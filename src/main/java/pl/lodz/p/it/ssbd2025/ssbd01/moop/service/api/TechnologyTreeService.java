package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.TechnologyTreeProjection;

import java.util.List;

@Service
public interface TechnologyTreeService {

    @PreAuthorize("permitAll()")
    List<TechnologyTreeProjection> getTechnologyTree();
}
