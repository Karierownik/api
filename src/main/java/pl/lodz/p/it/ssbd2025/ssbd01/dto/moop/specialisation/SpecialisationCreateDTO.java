package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation;

import java.util.UUID;

public record SpecialisationCreateDTO(
        String name,
        String description,
        UUID domainId
) {
}
