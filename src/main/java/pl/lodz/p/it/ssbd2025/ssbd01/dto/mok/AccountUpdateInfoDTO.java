package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import java.util.UUID;

public record AccountUpdateInfoDTO (
        @Etaggable UUID id,
        @Etaggable Long version,
        String firstName,
        String lastName
) implements EtagSignature {
}
