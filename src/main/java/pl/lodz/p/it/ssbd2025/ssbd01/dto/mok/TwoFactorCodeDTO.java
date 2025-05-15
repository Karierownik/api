package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

public record TwoFactorCodeDTO(

        @NotBlank(message = ValidationConsts.TWO_FACTOR_CODE_BLANK)
        @Size(min = ValidationConsts.TWO_FACTOR_CODE_MIN_LENGTH, message = ValidationConsts.TWO_FACTOR_CODE_TOO_SHORT)
        @Size(max = ValidationConsts.TWO_FACTOR_CODE_MAX_LENGTH, message = ValidationConsts.TWO_FACTOR_CODE_TOO_LONG)
        String code
) {}
