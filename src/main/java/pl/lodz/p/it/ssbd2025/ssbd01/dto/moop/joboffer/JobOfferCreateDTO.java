package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;

import java.util.Set;
import java.util.UUID;

public record JobOfferCreateDTO(
        String title,
        String content,
        UUID companyId,
        UUID locationId,
        WorkMode workMode,
        EmploymentType employmentType,
        String originURL,
        String expertiseArea,
        UUID specialisationId,
        Set<UUID> technologyIds
) {
}
