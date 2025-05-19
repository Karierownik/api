package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import java.util.List;
import java.util.UUID;

public record AccountOutputDTO(
        @Etaggable UUID id,
        @Etaggable Long version,
        String login,
        String email,
        String firstName,
        String lastName,
        boolean active,
        boolean verified,
        List<String> roles,
        String language,
        boolean isBlockedForInactivity
) implements EtagSignature {
}
