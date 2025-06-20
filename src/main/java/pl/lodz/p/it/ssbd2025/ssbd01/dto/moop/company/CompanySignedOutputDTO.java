package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.util.UUID;

public record CompanySignedOutputDTO(
        @Etaggable UUID id,
        @Etaggable Long version,
        @Sensitive
        String name,
        @Sensitive
        String email,
        String imageUrl
) implements EtagSignature, SensitiveToString {

    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}