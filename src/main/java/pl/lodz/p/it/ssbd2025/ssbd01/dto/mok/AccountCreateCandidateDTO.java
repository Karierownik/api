package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

public record AccountCreateCandidateDTO(
    @NotBlank(message = ValidationConsts.ACCOUNT_LOGIN_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_LOGIN_MIN_LENGTH, message = ValidationConsts.ACCOUNT_LOGIN_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_LOGIN_MAX_LENGTH, message = ValidationConsts.ACCOUNT_LOGIN_TOO_LONG)
    String login,

    @NotBlank(message = ValidationConsts.ACCOUNT_PASSWORD_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_PASSWORD_MIN_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_PASSWORD_MAX_LENGTH, message = ValidationConsts.ACCOUNT_PASSWORD_TOO_LONG)
    @Sensitive
    String password,

    @NotBlank(message = ValidationConsts.ACCOUNT_EMAIL_BLANK)
    @Email(message = ValidationConsts.ACCOUNT_EMAIL_INVALID_FORMAT)
    String email,

    @NotBlank(message = ValidationConsts.ACCOUNT_FIRST_NAME_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_FIRST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_FIRST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_LONG)
    @Sensitive
    String firstName,

    @NotBlank(message = ValidationConsts.ACCOUNT_LAST_NAME_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_LAST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_LAST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_LONG)
    @Sensitive
    String lastName,

    @Pattern(regexp = "^$|^(?=.{2,30}$)([A-Za-zĄĆĘŁŃÓŚŹŻąćęłńóśźż]{2,}(?:[\\s-][A-Za-zĄĆĘŁŃÓŚŹŻąćęłńóśźż]{2,})*)$", message = ValidationConsts.ACCOUNT_LOCATION_INVALID_FORMAT)
    String location
) implements SensitiveToString {
    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}

