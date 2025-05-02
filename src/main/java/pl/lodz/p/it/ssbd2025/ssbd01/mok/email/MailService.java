package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.util.Locale;

@Service
public interface MailService {
    void sendPasswordResetMail(String to, Locale locale, String token);
    void sendAccountBlockedMail(String to, Locale locale,Account account);
    void sendAccountUnblockedMail(String to,Locale locale,Account account);
    void sendRoleAddToAccountMail(String to, Locale locale, String login, String roleName);
    void sendRoleRemoveFromAccountMail(String to, Locale locale, String login, String roleName);
    void sendAccountRemovedMail(String to, Locale locale, String login);
}
