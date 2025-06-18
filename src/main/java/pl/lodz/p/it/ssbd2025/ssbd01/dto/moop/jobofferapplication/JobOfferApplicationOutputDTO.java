package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication;

import java.time.LocalDateTime;
import java.util.UUID;

public record JobOfferApplicationOutputDTO(
        UUID profileId,

        UUID jobOfferID,

        String cvFilePath,

        String emailToSendTo,

        LocalDateTime createdAt
) {
}
