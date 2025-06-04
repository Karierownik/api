package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology;

import java.util.UUID;

public record TechnologyOutputDTO(
        UUID id,
        String name,
        String description,
        int jobOfferCount,
        String imageUrl
) {
}
