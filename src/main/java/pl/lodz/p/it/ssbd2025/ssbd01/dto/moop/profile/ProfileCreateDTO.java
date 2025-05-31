package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile;

import java.util.Set;
import java.util.UUID;

public record ProfileCreateDTO(
        Set<UUID> technologies,
        String preferredWorkMode,
        String employmentType,
        Set<UUID> locations
) {
}
