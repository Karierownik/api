package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record JobOfferOutputDTO(
    UUID id,
    String title,
    String companyName,
    String companyImageUrl,
    String locationName,
    String workMode,
    String state,
    String employmentType,
    String specialisationName,
    LocalDateTime createdAt,
    Set<TechnologyOutputDTO> technologies
) {}
