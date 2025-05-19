package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public interface MailService {

    void sendPasswordResetMail(String to, Locale locale, String token);

    void sendAccountBlockedMail(String to, Locale locale,Account account);

    void sendAccountUnblockedMail(String to,Locale locale,Account account);

    void sendRoleAddToAccountMail(String to, Locale locale, String login, String roleName);

    void sendRoleRemoveFromAccountMail(String to, Locale locale, String login, String roleName);

    void sendAccountRemovedMail(String to, Locale locale, String login);

    void sendAccountTemporaryBlockedMail(String to, Locale locale, String login, LocalDateTime blockedTill);

    void sendAccountTemporaryUnblockedMail(String to,Locale locale,String login);

    void sendAccountCreatedVerificationMail(String to, Locale locale, String token);

    void sendAccountCreatedInfoMail(String to, Locale locale, String login, String password, String firstName, String lastName);

    void sendPasswordChangeMail(String to, Locale locale, String login, String password);

    void sendEmailUpdateMail(String to, Locale locale, String token);

    void sendEmailRevokeMail(String to, Locale locale, String token);

    void sendAccountActivatedMail(String to, Locale locale);

    void sendAccountEmailUpdatedInfoMail(String toNewEmail, String toOldEmail, Locale locale);

    void sendAdministratorLoginMail(String to, Locale locale, String ipAddress);

    void send2FAuthenticationCodeMail(String to, Locale locale, String code);

    void sendOneTimePasswordMail(String to, Locale locale, String password);

    void sendAccountUnblockAfterInactivityMail(String to, Locale locale, String token);
}
