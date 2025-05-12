package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import java.time.LocalDateTime;

public record LoginAttemptDTO(
        LocalDateTime time,
        String ipAddress,
        boolean success
) {
}
