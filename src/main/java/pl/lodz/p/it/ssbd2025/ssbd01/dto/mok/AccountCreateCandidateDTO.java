package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountCreateCandidateDTO {

    @NotBlank(message = ValidationConsts.ACCOUNT_LOGIN_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_LOGIN_MIN_LENGTH, message = ValidationConsts.ACCOUNT_LOGIN_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_LOGIN_MAX_LENGTH, message = ValidationConsts.ACCOUNT_LOGIN_TOO_LONG)
    private String login;

    @NotBlank(message = ValidationConsts.ACCOUNT_PASSWORD_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_PASSWORD_MIN_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_PASSWORD_MAX_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_LONG)
    private String password;

    @NotBlank(message = ValidationConsts.ACCOUNT_EMAIL_BLANK)
    @Email(message = ValidationConsts.ACCOUNT_EMAIL_INVALD_FORMAT)
    private String email;

    @NotBlank(message = ValidationConsts.ACCOUNT_FIRST_NAME_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_FIRST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_FIRST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_LONG)
    private String firstName;

    @NotBlank(message = ValidationConsts.ACCOUNT_LAST_NAME_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_LAST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_LAST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_LONG)
    private String lastName;
}
