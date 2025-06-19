package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication;

import java.time.LocalDateTime;

public record JobOfferShortApplicationOutputDTO(
        Boolean applied,
        LocalDateTime createdAt
) {
}
