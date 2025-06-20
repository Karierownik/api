package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile;

import jakarta.validation.constraints.NotNull;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;

import java.util.Set;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.PROFILE_LOCATIONS_IS_NULL;
import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.PROFILE_TECHNOLOGIES_IS_NULL;

public record ProfileCreateDTO(
        @NotNull(message = PROFILE_TECHNOLOGIES_IS_NULL)
        Set<UUID> technologies,

        @Sensitive
        @NotNull(message = ValidationConsts.PROFILE_PREFERRED_WORK_MODE_IS_NULL)
        WorkMode preferredWorkMode,

        @Sensitive
        @NotNull(message = ValidationConsts.PROFILE_PREFERRED_WORK_MODE_IS_NULL)
        EmploymentType employmentType,

        @NotNull(message = PROFILE_LOCATIONS_IS_NULL)
        Set<UUID> locations
) {
}
