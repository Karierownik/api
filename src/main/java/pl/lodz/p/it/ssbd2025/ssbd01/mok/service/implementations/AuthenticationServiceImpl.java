package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Limit;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionTimedOutException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.LoginAttempt;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BlockedAccountExceptionBadRequest;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.Invalid2faCodeException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.TokenExpiredException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok.AccountInactiveException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok.AccountNotVerifiedException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.*;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKLoginAttemptRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AuthenticationService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.TokenService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@MethodCallLogged
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationServiceImpl.class);
    private final AuthenticationManager authenticationManager;
    private final MailService mailService;
    private final MOKAccountRepository mokAccountRepository;
    private final MOKLoginAttemptRepository mokLoginAttemptRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthProvider authProvider;
    private final TokenService tokenService;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
    public Account login(String login, @Sensitive String password) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(login, password)
            );
        } catch (LockedException e) {
            throw new BlockedAccountExceptionUnauthorized();
        } catch (DisabledException e) {
            throw new NotVerifiedAccountException();
        } catch (AccountNotFoundException | BadCredentialsException e) {
            throw new InvalidLoginOrPasswordException();
        }
        Account authenticatedAccount = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);

        if (authenticatedAccount.isBlockedForInactivity()) {
            tokenService.createUnblockAfterInactivityToken(authenticatedAccount);
            throw new AccountBlockedDueToInactivityException();
        }

        return authenticatedAccount;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account verifyTwoFactorAuth(String authCode, String username) {
        if (authCode == null || authCode.isBlank()) {
            throw new Invalid2faCodeException();
        }
        Account account = mokAccountRepository.findByLogin(username).orElseThrow(AccountNotFoundException::new);
        Token token = tokenService.findValidTokenByAccountIdAndTokenType(account.getId(), TokenType.TWO_FACTOR_AUTH);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        if (!passwordEncoder.matches(authCode, token.getContent())) {
            throw new Invalid2faCodeException();
        }
        tokenService.delete(token); // token is used, so we delete it
        return account;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void saveSuccessfulLoginAttempt(String login, int loginAttemptLimit, String clientIP) {
        mokAccountRepository.findByLogin(login).ifPresent(account -> saveNewLoginAttempt(account, true, clientIP));
        log.info("Successful login attempt for account: " + login + " from " + clientIP);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Retryable(
            retryFor = {
                    ObjectOptimisticLockingFailureException.class,
                    TransactionTimedOutException.class
            },
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @Override
    public void saveFailedLoginAttempt(String login, int loginAttemptLimit, int loginAttemptBlockHours, String clientIP) {
        Optional<Account> optionalAccount = mokAccountRepository.findByLogin(login);
        if (optionalAccount.isEmpty()) {
            return;
        }
        Account account = optionalAccount.get();
        saveNewLoginAttempt(account, false, clientIP);
        List<LoginAttempt> lastLoginAttempts;
        if (account.getLastBlocked() != null) {
            lastLoginAttempts = mokLoginAttemptRepository.findLoginAttemptsByAccount_LoginAndTimeAfterOrderByTimeDesc(account.getLogin(), account.getLastBlocked(), Limit.of(loginAttemptLimit));
        } else {
            lastLoginAttempts = mokLoginAttemptRepository.findLoginAttemptsByAccount_LoginOrderByTimeDesc(account.getLogin(), Limit.of(loginAttemptLimit));
        }
        if (lastLoginAttempts.stream().filter(Predicate.not(LoginAttempt::isSuccess)).count() == loginAttemptLimit) {
            account.setBlockedTill(LocalDateTime.now().plusHours(loginAttemptBlockHours));
            account.setLastBlocked(LocalDateTime.now());
            mokAccountRepository.saveAndFlush(account);
            Locale accountLang = Locale.forLanguageTag(account.getLanguage());
            mailService.sendAccountTemporaryBlockedMail(account.getEmail(), accountLang, account.getLogin(), account.getBlockedTill());
        }
        log.warn("Failed login attempt for account: " + account.getLogin() + " from " + clientIP);
    }

    private void saveNewLoginAttempt(Account account, Boolean isSuccess, String clientIP) {
        mokLoginAttemptRepository.saveAndFlush(new LoginAttempt(account, LocalDateTime.now(), clientIP, isSuccess));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    public Account verifyOneTimeCode(String code, String login) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        Token token = tokenService.findValidTokenByAccountIdAndTokenType(account.getId(), TokenType.ONE_TIME_PASSWORD);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        if (!passwordEncoder.matches(code, token.getContent())) {
            throw new InvalidOneTimePasswordException();
        }
        tokenService.delete(token); // password is used, so we delete it
        return account;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    public void sendOneTimeCode(String email, Locale locale) {
        Account account = mokAccountRepository.findByEmail(email).orElseThrow(AccountNotFoundException::new);
        tokenService.deleteTokenOfType(account, TokenType.ONE_TIME_PASSWORD);
        verifyAccount(account);
        String oneTimePassword = authProvider.generateOneTimePassword(10);
        tokenService.createOneTimePasswordToken(account, oneTimePassword);
    }


    private void verifyAccount(Account account) {
        if (!account.isActive()) {
            throw new AccountInactiveException();
        }
        if (!account.isVerified()) {
            throw new AccountNotVerifiedException();
        }
        if (account.getBlockedTill() != null && account.getBlockedTill().isAfter(LocalDateTime.now())) {
            throw new BlockedAccountExceptionBadRequest();
        }
    }
}
