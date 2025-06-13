package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import java.util.UUID;

public record SpecialisationOutputForUpdateDTO(
        @Etaggable UUID id,
        String name,
        String description,
        SpecialisationDomainOutputDTO domain,
        @Etaggable Long version
) implements EtagSignature {
}