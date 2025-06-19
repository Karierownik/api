package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;

import java.util.UUID;

public record TechnologyOutputForUpdateDTO(
        @Etaggable UUID id,
        @Sensitive
        String name,
        @Sensitive
        String description,
        @Etaggable Long version
) implements EtagSignature {
}
