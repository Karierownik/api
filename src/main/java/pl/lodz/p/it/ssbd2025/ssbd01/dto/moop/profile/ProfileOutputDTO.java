package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;

import java.util.List;
import java.util.UUID;

public record ProfileOutputDTO (
    UUID id,
    Long version,
    List<ProfileTechnologyOutputDTO> technologies,
    WorkMode preferredWorkMode,
    EmploymentType employmentType,
    List<ProfileLocationOutputDTO> preferredLocations,
    int applicationLimit
    ){}
