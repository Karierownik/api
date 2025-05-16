package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

public record AccountUpdateEmailDTO(

        @NotBlank(message = ValidationConsts.ACCOUNT_EMAIL_BLANK)
        @Email(message = ValidationConsts.ACCOUNT_EMAIL_INVALID_FORMAT)
        String newEmail
) {
}
