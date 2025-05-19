package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@Primary
public class ThreadedMailService implements MailService {
    private final MailService mailService;

    public ThreadedMailService(@Qualifier("mainMailService") MailService mailService) {
        this.mailService = mailService;
    }

    @Override
    public void sendPasswordResetMail(String to, Locale locale, String token) {
        Thread.ofVirtual().start(() -> mailService.sendPasswordResetMail(to, locale, token));
    }

    @Override
    public void sendAccountBlockedMail(String to, Locale locale, Account account) {
        Thread.ofVirtual().start(() -> mailService.sendAccountBlockedMail(to, locale, account));
    }

    @Override
    public void sendAccountUnblockedMail(String to, Locale locale, Account account) {
        Thread.ofVirtual().start(() -> mailService.sendAccountUnblockedMail(to, locale, account));
    }

    @Override
    public void sendRoleAddToAccountMail(String to, Locale locale, String login, String roleName) {
        Thread.ofVirtual().start(() -> mailService.sendRoleAddToAccountMail(to, locale, login, roleName));
    }

    @Override
    public void sendRoleRemoveFromAccountMail(String to, Locale locale, String login, String roleName) {
        Thread.ofVirtual().start(() -> mailService.sendRoleRemoveFromAccountMail(to, locale, login, roleName));
    }

    @Override
    public void sendAccountRemovedMail(String to, Locale locale, String login) {
        Thread.ofVirtual().start(() -> mailService.sendAccountRemovedMail(to, locale, login));
    }

    @Override
    public void sendAccountTemporaryBlockedMail(String to, Locale locale, String login, LocalDateTime blockedTill) {
        Thread.ofVirtual().start(() -> mailService.sendAccountTemporaryBlockedMail(to, locale, login, blockedTill));
    }

    @Override
    public void sendAccountTemporaryUnblockedMail(String to, Locale locale, String login) {
        Thread.ofVirtual().start(() -> mailService.sendAccountTemporaryUnblockedMail(to, locale, login));
    }

    @Override
    public void sendAccountCreatedVerificationMail(String to, Locale locale, String token) {
        Thread.ofVirtual().start(() -> mailService.sendAccountCreatedVerificationMail(to, locale, token));
    }

    @Override
    public void sendAccountCreatedInfoMail(String to, Locale locale, String login, String password, String firstName, String lastName) {
        Thread.ofVirtual().start(() -> mailService.sendAccountCreatedInfoMail(to, locale, login, password, firstName, lastName));

    }

    @Override
    public void sendPasswordChangeMail(String to, Locale locale, String login, String password) {
        Thread.ofVirtual().start(() -> mailService.sendPasswordChangeMail(to, locale, login, password));
    }

    @Override
    public void sendEmailUpdateMail(String to, Locale locale, String token) {
        Thread.ofVirtual().start(() -> mailService.sendEmailUpdateMail(to, locale, token));
    }

    @Override
    public void sendEmailRevokeMail(String to, Locale locale, String token) {
        Thread.ofVirtual().start(() -> mailService.sendEmailRevokeMail(to, locale, token));
    }

    @Override
    public void sendAccountActivatedMail(String to, Locale locale) {
        Thread.ofVirtual().start(() -> mailService.sendAccountActivatedMail(to, locale));
    }

    @Override
    public void sendAccountEmailUpdatedInfoMail(String toNewEmail, String toOldEmail, Locale locale) {
        Thread.ofVirtual().start(() -> mailService.sendAccountEmailUpdatedInfoMail(toNewEmail, toOldEmail, locale));
    }

    @Override
    public void sendAdministratorLoginMail(String to, Locale locale, String ipAddress) {
        Thread.ofVirtual().start(() -> mailService.sendAdministratorLoginMail(to, locale, ipAddress));
    }

    @Override
    public void send2FAuthenticationCodeMail(String to, Locale locale, String code) {
        Thread.ofVirtual().start(() -> mailService.send2FAuthenticationCodeMail(to, locale, code));
    }

    @Override
    public void sendOneTimePasswordMail(String to, Locale locale, String password) {
        Thread.ofVirtual().start(() -> mailService.sendOneTimePasswordMail(to, locale, password));
    }

    @Override
    public void sendAccountUnblockAfterInactivityMail(String to, Locale locale, String token) {
        Thread.ofVirtual().start(() -> mailService.sendAccountUnblockAfterInactivityMail(to, locale, token));
    }
}
