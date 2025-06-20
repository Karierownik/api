package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company;


import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.util.UUID;

public record CompanyOutputDTO(
        UUID id,
        @Sensitive
        String name,
        @Sensitive
        String email,
        String imageUrl
) implements SensitiveToString {

    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}
