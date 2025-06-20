package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile;
import jakarta.validation.constraints.NotNull;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import java.util.Set;
import java.util.UUID;

public record ProfileUpdateDTO (
    @Etaggable
    @NotNull(message = ValidationConsts.PROFILE_ID_IS_NULL)
    UUID id,

    @Etaggable
    @NotNull(message = ValidationConsts.PROFILE_VERSION_IS_NULL)
    Long version,

    @NotNull(message = ValidationConsts.PROFILE_TECHNOLOGIES_IS_NULL)
    Set<UUID> technologies,

    @NotNull(message = ValidationConsts.PROFILE_PREFERRED_WORK_MODE_IS_NULL)
    WorkMode preferredWorkMode,

    @NotNull(message = ValidationConsts.PROFILE_EMPLOYMENT_TYPE_IS_NULL)
    EmploymentType employmentType,

    @NotNull(message = ValidationConsts.PROFILE_LOCATIONS_IS_NULL)
    Set<UUID> locations

) implements EtagSignature {
}
