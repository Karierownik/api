package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

public record CompanyCreateDTO(

        @NotBlank(message = ValidationConsts.COMPANY_NAME_BLANK)
        String name,

        @NotBlank(message = ValidationConsts.COMPANY_EMAIL_BLANK)
        @Email(message = ValidationConsts.COMPANY_EMAIL_INVALID_FORMAT)
        String email
) {
}
