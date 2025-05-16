package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import java.util.UUID;

public record AccountUpdateInfoDTO (

        @Etaggable UUID id,

        @Etaggable Long version,

        @NotBlank(message = ValidationConsts.ACCOUNT_FIRST_NAME_BLANK)
        @Size(min = ValidationConsts.ACCOUNT_FIRST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_SHORT)
        @Size(max = ValidationConsts.ACCOUNT_FIRST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_LONG)
        String firstName,

        @NotBlank(message = ValidationConsts.ACCOUNT_LAST_NAME_BLANK)
        @Size(min = ValidationConsts.ACCOUNT_LAST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_SHORT)
        @Size(max = ValidationConsts.ACCOUNT_LAST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_LONG)
        String lastName

) implements EtagSignature {
}
