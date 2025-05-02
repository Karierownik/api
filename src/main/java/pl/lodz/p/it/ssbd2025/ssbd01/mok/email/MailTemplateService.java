package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public interface MailTemplateService {
    String getPasswordResetHtml(Locale locale, String token);
    String getAccountBlockedHtml(Locale locale, String username);
    String getAccountUnblockedHtml(Locale locale, String username);
    String getRoleAddToAccountHtml(Locale locale, String login, String roleName);
    String getRoleRemoveFromAccountHtml(Locale locale, String login, String roleName);
    String getAccountRemovedHtml(Locale locale, String login);

}
