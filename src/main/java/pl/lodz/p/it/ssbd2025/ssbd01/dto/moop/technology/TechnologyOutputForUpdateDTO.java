package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.util.UUID;

public record TechnologyOutputForUpdateDTO(
        @Etaggable UUID id,
        @Sensitive
        String name,
        @Sensitive
        String description,
        @Etaggable Long version
) implements EtagSignature, SensitiveToString {

        @SneakyThrows
        @Override
        public String toString() {
                return sensitiveToString();
        }
}