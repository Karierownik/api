package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;

import java.time.LocalDate;
import java.util.Set;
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
        String companyImageUrl,
        String specialisationName,
        LocalDate expirationDate,
        Set<TechnologyOutputDTO> technologies
) implements EtagSignature {}
