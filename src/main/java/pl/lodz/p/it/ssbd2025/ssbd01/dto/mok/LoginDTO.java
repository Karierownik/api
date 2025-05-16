package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.ToString;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;


public record LoginDTO(

    @NotEmpty
    @Size(min = ValidationConsts.ACCOUNT_LOGIN_MIN_LENGTH, message = ValidationConsts.ACCOUNT_LOGIN_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_LOGIN_MAX_LENGTH, message = ValidationConsts.ACCOUNT_LOGIN_TOO_LONG)
    String login,

    @NotEmpty
    @ToString.Exclude
    @Size(min = ValidationConsts.ACCOUNT_PASSWORD_MIN_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_SHORT)
    String password

) {}
