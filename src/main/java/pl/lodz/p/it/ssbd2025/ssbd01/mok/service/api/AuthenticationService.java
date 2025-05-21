package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api;

import org.springframework.security.access.prepost.PreAuthorize;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.util.Locale;

public interface AuthenticationService {

    @PreAuthorize("isAnonymous()")
    Account login(String username, String password);

    @PreAuthorize("isAnonymous()")
    Account verifyTwoFactorAuth(String authCode, String username);

    @PreAuthorize("permitAll()")
    void saveSuccessfulLoginAttempt(String login, int loginAttemptLimit, String clientIP);

    @PreAuthorize("permitAll()")
    void saveFailedLoginAttempt(String login, int loginAttemptLimit, int loginAttemptBlockHours, String clientIP);

    @PreAuthorize("isAnonymous()")
    Account verifyOneTimeCode(String code, String email);

    @PreAuthorize("isAnonymous()")
    void sendOneTimeCode(String email, Locale locale);
}
