package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.domain;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.util.UUID;

public record DomainOutputDTO(
        UUID id,
        @Sensitive
        String name,
        @Sensitive
        String description
) implements SensitiveToString {
    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}
