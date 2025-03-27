package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import java.util.List;

public record AccountOutputDTO(
        String login,
        String email,
        String firstName,
        String lastName,
        boolean active,
        boolean verified,
        List<String> roles
) {
}
