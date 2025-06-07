package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company;

import jakarta.validation.constraints.NotBlank;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import java.util.UUID;


public record CompanyUpdateDTO(
        @Etaggable
        UUID id,

        @Etaggable
        Long version,

        @NotBlank(message = ValidationConsts.COMPANY_NAME_BLANK)
        String name,

        @NotBlank(message = ValidationConsts.COMPANY_EMAIL_BLANK)
        String email
) implements EtagSignature {
}
