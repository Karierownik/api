package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import java.util.List;

public record AccountOutputSelfDTO(
        @Etaggable Long version,
        String login,
        String email,
        String firstName,
        String lastName,
        boolean active,
        boolean verified,
        List<String> roles,
        String language,
        boolean is2faEnabled
) implements EtagSignature {
}
