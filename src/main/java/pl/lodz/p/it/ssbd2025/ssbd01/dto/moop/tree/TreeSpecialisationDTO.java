package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.tree;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record TreeSpecialisationDTO(
        UUID id,
        String name,
        String description,
        List<TreeTechnologyDTO> technologies
) {
    public TreeSpecialisationDTO {
        technologies = technologies != null ? technologies : new ArrayList<>();
    }
}
