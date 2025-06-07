package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import java.util.UUID;

public record CompanySignedOutputDTO(
        @Etaggable UUID id,
        @Etaggable Long version,
        String name,
        String email,
        String imageUrl
) implements EtagSignature {
}
