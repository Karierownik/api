package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

public record AccountAttributeDTO(

        @NotBlank(message = ValidationConsts.ATTRIBUTE_NAME_BLANK)
        @Size(min = ValidationConsts.ATTRIBUTE_NAME_MIN_LENGTH, message = ValidationConsts.ATTRIBUTE_NAME_TOO_SHORT)
        @Size(max = ValidationConsts.ATTRIBUTE_NAME_MAX_LENGTH, message = ValidationConsts.ATTRIBUTE_NAME_TOO_LONG)
        String name,

        @NotBlank(message = ValidationConsts.ATTRIBUTE_VALUE_BLANK)
        @Size(min = ValidationConsts.ATTRIBUTE_VALUE_MIN_LENGTH, message = ValidationConsts.ATTRIBUTE_VALUE_TOO_SHORT)
        @Size(max = ValidationConsts.ATTRIBUTE_VALUE_MAX_LENGTH, message = ValidationConsts.ATTRIBUTE_VALUE_TOO_LONG)
        String value
) {
}