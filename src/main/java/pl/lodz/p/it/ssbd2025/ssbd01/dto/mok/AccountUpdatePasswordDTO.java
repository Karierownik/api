package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

public record AccountUpdatePasswordDTO (

        @NotBlank(message = ValidationConsts.ACCOUNT_PASSWORD_BLANK)
        @Size(min = ValidationConsts.ACCOUNT_PASSWORD_MIN_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_SHORT)
        @Size(max = ValidationConsts.ACCOUNT_PASSWORD_MAX_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_LONG)
        String password,

        @NotBlank(message = ValidationConsts.ACCOUNT_TOKEN_BLANK)
        String token
) {}
