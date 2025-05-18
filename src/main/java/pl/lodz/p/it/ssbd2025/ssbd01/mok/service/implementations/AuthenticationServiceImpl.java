package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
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
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.TokenNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.BlockedAccountExceptionUnauthorized;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.InvalidLoginOrPasswordException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.InvalidOneTimePasswordException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.NotVerifiedAccountException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKLoginAttemptRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.TokenRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AuthenticationService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.TokenService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@MethodCallLogged
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final MailService mailService;
    private final MOKAccountRepository mokAccountRepository;
    private final MOKLoginAttemptRepository mokLoginAttemptRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthProvider authProvider;
    private final TokenService tokenService;

    @Override
    public Account login(String login, String password) {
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
        return mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account verifyTwoFactorAuth(String authCode, String username) {
        if (authCode == null || authCode.isBlank()) {
            throw new Invalid2faCodeException();
        }
        Account account = mokAccountRepository.findByLogin(username).orElseThrow(AccountNotFoundException::new);
        Token token = tokenRepository.findByAccount_IdAndTokenType(account.getId(), TokenType.TWO_FACTOR_AUTH)
                .orElseThrow(TokenNotFoundException::new);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        if (!passwordEncoder.matches(authCode, token.getContent())) {
            throw new Invalid2faCodeException();
        }
        tokenRepository.delete(token); // token is used, so we delete it
        return account;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void saveSuccessfulLoginAttempt(String login, int loginAttemptLimit, String clientIP) {
        mokAccountRepository.findByLogin(login).ifPresent(account -> saveNewLoginAttempt(account, true, clientIP));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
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
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    public void saveNewLoginAttempt(Account account, Boolean isSuccess, String clientIP) {
        mokLoginAttemptRepository.saveAndFlush(new LoginAttempt(account, LocalDateTime.now(), clientIP, isSuccess));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    public Account verifyOneTimeCode(String code, String login) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        Token token = tokenRepository.findByAccount_IdAndTokenType(account.getId(), TokenType.ONE_TIME_PASSWORD)
                .orElseThrow(TokenNotFoundException::new);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        if (!passwordEncoder.matches(code, token.getContent())) {
            throw new InvalidOneTimePasswordException();
        }
        tokenRepository.delete(token); // password is used, so we delete it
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
