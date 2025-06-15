package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile;

import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ProfileOutputDTO (
        @Etaggable UUID id,
        @Etaggable Long version,
        List<TechnologyOutputDTO> technologies,
        WorkMode preferredWorkMode,
        EmploymentType employmentType,
        List<ProfileLocationOutputDTO> preferredLocations,
        int applicationLimit,
        LocalDateTime createdAt
    )implements EtagSignature {}
