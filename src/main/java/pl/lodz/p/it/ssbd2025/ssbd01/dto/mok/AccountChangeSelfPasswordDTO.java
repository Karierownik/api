package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

public record AccountChangeSelfPasswordDTO(

        @NotBlank(message = ValidationConsts.ACCOUNT_PASSWORD_BLANK)
        @Size(min = ValidationConsts.ACCOUNT_PASSWORD_MIN_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_SHORT)
        @Size(max = ValidationConsts.ACCOUNT_PASSWORD_MAX_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_LONG)
        @Sensitive
        String oldPassword,

        @NotBlank(message = ValidationConsts.ACCOUNT_PASSWORD_BLANK)
        @Size(min = ValidationConsts.ACCOUNT_PASSWORD_MIN_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_SHORT)
        @Size(max = ValidationConsts.ACCOUNT_PASSWORD_MAX_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_LONG)
        @Sensitive
        String newPassword
) implements SensitiveToString {
    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}
