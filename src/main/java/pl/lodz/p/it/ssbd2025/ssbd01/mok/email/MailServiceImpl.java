package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.time.LocalDateTime;
import java.util.Locale;

@AllArgsConstructor
@Service
@Qualifier("mainMailService")
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;
    private ResourceBundleMessageSource emailMessageSource;
    private MailTemplateService mailTemplateService;


    private void sendHtmlMessage(String to, String subject, String htmlBody) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setFrom("noreply@team-1.proj-sum.it.p.lodz.pl");
        helper.setText(htmlBody, true);
        mailSender.send(message);
    }


    @Override
    public void sendPasswordResetMail(String to,Locale locale, String token) {
        String subject = emailMessageSource.getMessage("reset.password.subject", null, locale);
        String htmlBody = mailTemplateService.getPasswordResetHtml(locale, token);
        try {
            sendHtmlMessage(to,subject,htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendAccountBlockedMail(String to,Locale locale, Account account) {
        String subject = emailMessageSource.getMessage("account.blocked.subject", null, locale);
        String htmlBody = mailTemplateService.getAccountBlockedHtml(locale,account.getLogin());
        try {
            sendHtmlMessage(to,subject,htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendAccountUnblockedMail(String to, Locale locale, Account account) {
        String subject = emailMessageSource.getMessage("account.unblocked.subject", null, locale);
        String htmlBody = mailTemplateService.getAccountUnblockedHtml(locale,account.getLogin());
        try {
            sendHtmlMessage(to,subject,htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendRoleAddToAccountMail(String to, Locale locale, String login, String roleName) {
        String subject = emailMessageSource.getMessage("role.added.subject", null, locale);
        String htmlBody = mailTemplateService.getRoleAddToAccountHtml(locale, login, roleName);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendRoleRemoveFromAccountMail(String to, Locale locale, String login, String roleName) {
        String subject = emailMessageSource.getMessage("role.removed.subject", null, locale);
        String htmlBody = mailTemplateService.getRoleRemoveFromAccountHtml(locale, login, roleName);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendAccountRemovedMail(String to, Locale locale, String login) {
        String subject = emailMessageSource.getMessage("account.removed.subject", null, locale);
        String htmlBody = mailTemplateService.getAccountRemovedHtml(locale, login);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendAccountTemporaryBlockedMail(String to, Locale locale, String login, LocalDateTime blockedTill) {
        String subject = emailMessageSource.getMessage("account.temporary.block.subject", null, locale);
        String htmlBody = mailTemplateService.getAccountTemporaryBlockedHtml(locale,login,blockedTill);
        try {
            sendHtmlMessage(to,subject,htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendAccountTemporaryUnblockedMail(String to, Locale locale, String login) {
        String subject = emailMessageSource.getMessage("account.temporary.unblock.subject", null, locale);
        String htmlBody = mailTemplateService.getAccountTemporaryUnblockedHtml(locale,login);
        try {
            sendHtmlMessage(to,subject,htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendAccountCreatedVerificationMail(String to, Locale locale, String token) {
        String subject = emailMessageSource.getMessage("account.created.verification.subject", null, locale);
        String htmlBody = mailTemplateService.getAccountCreatedVerificationHtml(locale, token);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendAccountCreatedInfoMail(String to, Locale locale, String login, String password, String firstName, String lastName) {
        String subject = emailMessageSource.getMessage("account.created.info.subject", null, locale);
        String htmlBody = mailTemplateService.getAccountCreatedInfoHtml(locale, login, password, firstName, lastName);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendPasswordChangeMail(String to, Locale locale, String login, String password) {
        String subject = emailMessageSource.getMessage("password.change.subject", null, locale);
        String htmlBody = mailTemplateService.getPasswordChangeHtml(locale, login, password);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendEmailUpdateMail(String to, Locale locale, String token) {
        String subject = emailMessageSource.getMessage("email.update.subject", null, locale);
        String htmlBody = mailTemplateService.getEmailUpdateHtml(locale, token);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendEmailRevokeMail(String to, Locale locale, String token) {
        String subject = emailMessageSource.getMessage("email.revoke.subject", null, locale);
        String htmlBody = mailTemplateService.getEmailRevokeHtml(locale, token);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendAccountEmailUpdatedInfoMail(String toNewEmail, String toOldEmail, Locale locale) {
        String subject = emailMessageSource.getMessage("email.updated.info.subject", null, locale);
        String htmlBody = mailTemplateService.getAccountEmailUpdatedInfoHtml(toNewEmail, locale);
        try {
            sendHtmlMessage(toNewEmail, subject, htmlBody);
            sendHtmlMessage(toOldEmail, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void sendAdministratorLoginMail(String to, Locale locale, String ipAddress) {
        String subject = emailMessageSource.getMessage("administrator.login.subject", null, locale);
        String htmlBody = mailTemplateService.getAdministratorLoginHtml(locale, ipAddress);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Override
    public void send2FAuthenticationCodeMail(String to, Locale locale, String code) {
        String subject = emailMessageSource.getMessage("2fa.code.subject", null, locale);
        String htmlBody = mailTemplateService.get2FAuthenticationCodeHtml(locale, code);
        try {
            sendHtmlMessage(to, subject, htmlBody);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
