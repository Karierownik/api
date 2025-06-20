package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

public record CompanyCreateDTO(
        @Sensitive
        @NotBlank(message = ValidationConsts.COMPANY_NAME_BLANK)
        String name,

        @Sensitive
        @NotBlank(message = ValidationConsts.COMPANY_EMAIL_BLANK)
        @Email(message = ValidationConsts.COMPANY_EMAIL_INVALID_FORMAT)
        String email
) implements SensitiveToString {

        @SneakyThrows
        @Override
        public String toString() {
                return sensitiveToString();
        }
}
