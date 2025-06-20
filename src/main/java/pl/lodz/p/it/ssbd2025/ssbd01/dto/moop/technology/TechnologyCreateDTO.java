package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

public record TechnologyCreateDTO(
        @Sensitive
        @NotBlank(message = ValidationConsts.TECHNOLOGY_NAME_BLANK)
        @Size(min = ValidationConsts.TECHNOLOGY_NAME_MIN_LENGTH, message = ValidationConsts.TECHNOLOGY_NAME_TOO_SHORT)
        @Size(max = ValidationConsts.TECHNOLOGY_NAME_MAX_LENGTH, message = ValidationConsts.TECHNOLOGY_NAME_TOO_LONG)
        String name,

        @Sensitive
        @NotBlank(message = ValidationConsts.TECHNOLOGY_DESCRIPTION_BLANK)
        @Size(min = ValidationConsts.TECHNOLOGY_DESCRIPTION_MIN_LENGTH, message = ValidationConsts.TECHNOLOGY_DESCRIPTION_TOO_SHORT)
        @Size(max = ValidationConsts.TECHNOLOGY_DESCRIPTION_MAX_LENGTH, message = ValidationConsts.TECHNOLOGY_DESCRIPTION_TOO_LONG)
        String description
) implements SensitiveToString {

        @SneakyThrows
        @Override
        public String toString() {
                return sensitiveToString();
        }
}
