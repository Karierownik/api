package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;

import java.util.UUID;

public record TechnologyOutputDTO(
        UUID id,
        @Sensitive
        String name,
        @Sensitive
        String description,
        int jobOfferCount,
        String imageUrl
) {
}
