package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.tree;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record TreeDomainDTO(
        UUID id,
        String name,
        String description,
        List<TreeSpecialisationDTO> specialisations
) {
    public TreeDomainDTO {
        specialisations = specialisations != null ? specialisations : new ArrayList<>();
    }
}
