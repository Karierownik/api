package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.util.List;

public record AccountOutputSelfDTO(
        @Etaggable Long version,
        String login,
        String email,
        @Sensitive String firstName,
        @Sensitive String lastName,
        boolean active,
        boolean verified,
        List<String> roles,
        String language,
        boolean is2faEnabled
) implements EtagSignature, SensitiveToString {
    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}
