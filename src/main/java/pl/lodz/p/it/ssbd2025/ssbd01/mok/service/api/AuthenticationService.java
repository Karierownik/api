package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.util.Locale;

public interface AuthenticationService {

    Account login(String username, String password);

    Account verifyTwoFactorAuth(String authCode, String username);

    void saveSuccessfulLoginAttempt(String login, int loginAttemptLimit, String clientIP);

    void saveFailedLoginAttempt(String login, int loginAttemptLimit, int loginAttemptBlockHours, String clientIP);

    Account verifyOneTimeCode(String code, String email);

    void sendOneTimeCode(String email, Locale locale);
}
