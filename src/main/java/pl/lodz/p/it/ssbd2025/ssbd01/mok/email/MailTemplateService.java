package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public interface MailTemplateService {

    String getPasswordResetHtml(Locale locale, String token);

    String getAccountBlockedHtml(Locale locale, String username);

    String getAccountUnblockedHtml(Locale locale, String username);

    String getRoleAddToAccountHtml(Locale locale, String login, String roleName);

    String getRoleRemoveFromAccountHtml(Locale locale, String login, String roleName);

    String getAccountTemporaryBlockedHtml(Locale locale, String username, LocalDateTime blockedTill);

    String getAccountTemporaryUnblockedHtml(Locale locale, String username);

    String getAccountRemovedHtml(Locale locale, String login);

    String getAccountCreatedVerificationHtml(Locale locale, String token);

    String getAccountCreatedInfoHtml(Locale locale, String login, String password, String firstName, String lastName);

    String getPasswordChangeHtml(Locale locale, String login, String password);

    String getEmailUpdateHtml(Locale locale, String token);

    String getEmailRevokeHtml(Locale locale, String token);

    String getAccountActivatedHtml(Locale locale);

    String getAccountEmailUpdatedInfoHtml(String newEmail, Locale locale);

    String getAdministratorLoginHtml(Locale locale, String ipAddress);

    String get2FAuthenticationCodeHtml(Locale locale, String code);

    String getOneTimePasswordHtml(Locale locale, String password);

    String getAccountUnblockAfterInactivityHtml(Locale locale, String token);
}
