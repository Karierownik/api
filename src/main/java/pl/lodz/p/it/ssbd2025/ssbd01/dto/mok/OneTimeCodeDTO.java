package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

public record OneTimeCodeDTO(
        @NotBlank(message = ValidationConsts.ONE_TIME_CODE_BLANK)
        @Size(min = ValidationConsts.ONE_TIME_CODE_MIN_LENGTH, message = ValidationConsts.ONE_TIME_CODE_TOO_SHORT)
        @Size(max = ValidationConsts.ONE_TIME_CODE_MAX_LENGTH, message = ValidationConsts.ONE_TIME_CODE_TOO_LONG)
        String code
) {}
