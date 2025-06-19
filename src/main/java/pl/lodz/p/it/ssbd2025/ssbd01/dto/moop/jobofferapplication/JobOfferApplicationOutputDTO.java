package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication;

import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;

import java.time.LocalDateTime;

public record JobOfferApplicationOutputDTO(
        JobOfferOutputDTO jobOffer,
        String cvFilePath,
        LocalDateTime createdAt
) {
}
