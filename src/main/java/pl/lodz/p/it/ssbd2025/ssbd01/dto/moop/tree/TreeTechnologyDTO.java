package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.tree;

import java.util.UUID;

public record TreeTechnologyDTO(
        UUID id,
        String name,
        String description,
        String imageUrl,
        int jobOfferCount
) {

}
