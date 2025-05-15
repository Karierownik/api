package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

public record AccountUpdateLanguageDTO(

        @NotBlank(message = ValidationConsts.ACCOUNT_LANGUAGE_BLANK)
        @Size(min = ValidationConsts.ACCOUNT_LANGUAGE_LENGTH_INT, max = ValidationConsts.ACCOUNT_LANGUAGE_LENGTH_INT, message = ValidationConsts.ACCOUNT_LANGUAGE_LENGTH)
        String language
) {
}
