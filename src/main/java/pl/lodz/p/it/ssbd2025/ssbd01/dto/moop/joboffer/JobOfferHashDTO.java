package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferState;

import java.util.UUID;

public record JobOfferHashDTO(
        UUID id,
        UUID jobOfferId,
        String content,
        JobOfferState state,
        String originUrl
) {
}
