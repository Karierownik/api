package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.time.LocalDateTime;
import java.util.UUID;

public record TechnologyOutputDTO(
        UUID id,
        @Sensitive
        String name,
        @Sensitive
        String description,
        int jobOfferCount,
        String imageUrl,
        LocalDateTime modifiedAt,
        LocalDateTime createdAt
) implements SensitiveToString {

        @SneakyThrows
        @Override
        public String toString() {
                return sensitiveToString();
        }
}
