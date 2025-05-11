package pl.lodz.p.it.ssbd2025.ssbd01.utils.listeners;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.LoginAttempt;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKLoginAttemptRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

@Component
@Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "mokTransactionManager")
@RequiredArgsConstructor
public class LoginAttemptEventListener {
    private final MOKLoginAttemptRepository mokLoginAttemptRepository;
    private final MOKAccountRepository mokAccountRepository;
    private final MailService mailService;

    @Value("${login.attempt.limit}")
    private int loginAttemptLimit;

    @Value("${login.attempt.block.hours}")
    private int loginAttemptBlockHours;

    private String getClientIP() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return "unknown";

        HttpServletRequest request = attrs.getRequest();
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0];
        }
        return ip;
    }

    public void saveNewLoginAttempt(Account account, Boolean isSuccess) {
        int attemptsCount = mokLoginAttemptRepository.countAllByAccount_Login(account.getLogin());
        if (attemptsCount >= loginAttemptLimit) {
            mokLoginAttemptRepository.deleteAll();
        }
        mokLoginAttemptRepository.saveAndFlush(new LoginAttempt(account, LocalDateTime.now(), getClientIP(), isSuccess));
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        UserDetails principal = (UserDetails) event.getAuthentication().getPrincipal();
        String username = principal.getUsername();
        Optional<Account> optionalAccount = mokAccountRepository.findByLogin(username);
        optionalAccount.ifPresent(account -> saveNewLoginAttempt(account, true));
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        if (!(event.getException() instanceof BadCredentialsException)) {
            return;
        }

        String username = (String) event.getAuthentication().getPrincipal();
        Optional<Account> optionalAccount = mokAccountRepository.findByLogin(username);
        if (optionalAccount.isEmpty()) {
            return;
        }
        Account account = optionalAccount.get();
        saveNewLoginAttempt(account, false);
        long failedLoginAttempts = mokLoginAttemptRepository.findLoginAttemptsByAccount_Login(account.getLogin()).stream().filter(Predicate.not(LoginAttempt::isSuccess)).count();
        if(failedLoginAttempts >= loginAttemptLimit) {
            account.setBlockedTill(LocalDateTime.now().plusHours(loginAttemptBlockHours));
            mokAccountRepository.saveAndFlush(account);
            Locale accountLang = Locale.forLanguageTag(account.getLanguage());
            mailService.sendAccountTemporaryBlockedMail(account.getEmail(), accountLang, account.getLogin(), account.getBlockedTill());
        }


    }
}
