package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record AccountOutputDTO(
        @Etaggable UUID id,
        @Etaggable Long version,
        String login,
        String email,
        @Sensitive String firstName,
        @Sensitive String lastName,
        boolean active,
        boolean verified,
        List<String> roles,
        String language,
        boolean blockedForInactivity,
        LocalDateTime modifiedAt,
        LocalDateTime createdAt
) implements EtagSignature, SensitiveToString {
    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}
