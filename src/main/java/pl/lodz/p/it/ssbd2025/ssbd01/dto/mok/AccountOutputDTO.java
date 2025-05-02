package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import java.util.List;
import java.util.UUID;

public record AccountOutputDTO(
        UUID id,
        Long version,
        String login,
        String email,
        String firstName,
        String lastName,
        boolean active,
        boolean verified,
        List<String> roles,
        String language
) {
}
