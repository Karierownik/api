package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile;
import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.util.Set;
import java.util.UUID;

public record ProfileUpdateDTO (
    @Etaggable
    UUID id,

    @Etaggable
    Long version,

    @Sensitive
    Set<UUID> technologies,

    @Sensitive
    WorkMode preferredWorkMode,

    @Sensitive
    EmploymentType employmentType,

    @Sensitive
    Set<UUID> locations

    // Add NotNull annotations
) implements EtagSignature, SensitiveToString {

    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}
