package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.SignedDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

@Getter @Setter
@NoArgsConstructor
public class AccountUpdateInfoDTO extends SignedDTO {

    @Size(min = ValidationConsts.ACCOUNT_FIRST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_FIRST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_LONG)
    private String firstName;

    @Size(min = ValidationConsts.ACCOUNT_LAST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_LAST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_LONG)
    private String lastName;
}
