package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile;

import jakarta.validation.constraints.NotNull;
import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.*;

import java.util.Set;
import java.util.UUID;

public record ProfileCreateDTO(
        @NotNull(message = PROFILE_TECHNOLOGIES_IS_NULL)
        Set<UUID> technologies,
        String preferredWorkMode,
        String employmentType,
        @NotNull(message = PROFILE_LOCATIONS_IS_NULL)
        Set<UUID> locations
) {
}
