package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.time.LocalDateTime;
import java.util.UUID;

public record SpecialisationOutputDTO(
        UUID id,
        @Sensitive
        String name,
        @Sensitive
        String description,
        SpecialisationDomainOutputDTO domain,
        boolean hasAnyJobOffers,
        LocalDateTime modifiedAt,
        LocalDateTime createdAt
) implements SensitiveToString {

    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}
