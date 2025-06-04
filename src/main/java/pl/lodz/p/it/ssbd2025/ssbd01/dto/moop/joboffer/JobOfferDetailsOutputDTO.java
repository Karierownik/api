package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;

import java.util.List;
import java.util.UUID;

public record JobOfferDetailsOutputDTO(
        UUID id,
        String version,
        String title,
        String companyName,
        String content,
        String locationName,
        String workMode,
        String originUrl,
        String employmentType,
        String expertiseArea,
        String companyEmail,
        String specialisationName,
        List<String> technologies
) implements EtagSignature {}
