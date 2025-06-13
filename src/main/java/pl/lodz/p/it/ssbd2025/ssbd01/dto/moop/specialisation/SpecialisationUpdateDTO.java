package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.util.UUID;

public record SpecialisationUpdateDTO(
        @Etaggable UUID id,
        String name,
        String description,
        UUID domainId,
        @Etaggable Long version
) implements SensitiveToString, EtagSignature {

    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}

