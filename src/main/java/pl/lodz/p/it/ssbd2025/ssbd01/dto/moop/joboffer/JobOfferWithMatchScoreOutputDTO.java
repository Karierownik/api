package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

public record JobOfferWithMatchScoreOutputDTO(
        int matchScore,
        JobOfferOutputDTO jobOffer
) {
}
