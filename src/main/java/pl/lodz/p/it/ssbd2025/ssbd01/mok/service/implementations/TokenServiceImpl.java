package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.TokenExpiredException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.TokenNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.TokenRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.TokenService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders.Base64UUIDencoder;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.schedulers.SchedulerService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@MethodCallLogged
public class TokenServiceImpl implements TokenService {

    private final TokenRepository tokenRepository;
    private final SchedulerService taskScheduler;
    private final MailService mailService;
    private final ApplicationContext applicationContext;

    private final PasswordEncoder passwordEncoder;

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void createPasswordResetToken(Account account) {
        Token token = new Token(TokenType.PASSWORD_RESET, account, LocalDateTime.now().plusMinutes(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES));
        tokenRepository.save(token);

        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendPasswordResetMail(account.getEmail(), accountLang, Base64UUIDencoder.encode(token.getId()));

        taskScheduler.schedule(() -> applicationContext.getBean(TokenServiceImpl.class).resendTokenIfExists(token.getId()), Instant.now().plusSeconds(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES / 2 * 60));
        taskScheduler.schedule(() -> applicationContext.getBean(TokenServiceImpl.class).deleteById(token.getId()), Instant.now().plusSeconds(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES * 60));
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    public void resendTokenIfExists(UUID tokenId) {
        Token token = tokenRepository.findById(tokenId).orElseThrow(TokenNotFoundException::new);
        Locale accountLang = Locale.forLanguageTag(token.getAccount().getLanguage());
        switch (token.getTokenType()) {
            case PASSWORD_RESET ->
                    mailService.sendPasswordResetMail(token.getAccount().getEmail(), accountLang, Base64UUIDencoder.encode(token.getId()));
            case VERIFY_ACCOUNT ->
                    mailService.sendAccountCreatedVerificationMail(token.getAccount().getEmail(), accountLang, Base64UUIDencoder.encode(token.getId()));
            case CHANGE_EMAIL ->
                    mailService.sendEmailUpdateMail(token.getContent(), accountLang, Base64UUIDencoder.encode(token.getId()));
            case ONE_TIME_PASSWORD -> throw new UnsupportedOperationException("Not supported yet.");
            case TWO_FACTOR_AUTH -> throw new UnsupportedOperationException("Not supported yet.");
        }
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void createChangeEmailToken(Account account, String newEmail) {
        Token token = new Token(newEmail, TokenType.CHANGE_EMAIL, account, LocalDateTime.now().plusMinutes(ApplicationConsts.EMAIL_CHANGE_TOKEN_EXPIRATION_MINUTES));
        tokenRepository.saveAndFlush(token);

        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendEmailUpdateMail(newEmail, accountLang, Base64UUIDencoder.encode(token.getId()));
        taskScheduler.schedule(() -> applicationContext.getBean(TokenServiceImpl.class).resendTokenIfExists(token.getId()), Instant.now().plusSeconds(ApplicationConsts.EMAIL_CHANGE_TOKEN_EXPIRATION_MINUTES / 2 * 60));
        taskScheduler.schedule(() -> applicationContext.getBean(TokenServiceImpl.class).deleteById(token.getId()), Instant.now().plusSeconds(ApplicationConsts.EMAIL_CHANGE_TOKEN_EXPIRATION_MINUTES * 60));
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void createRevokeEmailChangeToken(Account account, String oldEmail) {
        Token token = new Token(oldEmail, TokenType.CHANGE_EMAIL, account, LocalDateTime.now().plusHours(ApplicationConsts.REVOKE_EMAIL_CHANGE_TOKEN_EXPIRATION_HOURS));
        tokenRepository.saveAndFlush(token);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendEmailRevokeMail(oldEmail, accountLang, Base64UUIDencoder.encode(token.getId()));
        taskScheduler.schedule(() -> applicationContext.getBean(TokenServiceImpl.class).deleteById(token.getId()), Instant.now().plusSeconds(ApplicationConsts.REVOKE_EMAIL_CHANGE_TOKEN_EXPIRATION_HOURS * 60 * 60));
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void createActivationToken(Account account) {
        Token token = tokenRepository.save(
                new Token(TokenType.VERIFY_ACCOUNT, account, LocalDateTime.now().plusHours(ApplicationConsts.EMAIL_VERIFICATION_TOKEN_EXPIRATION_HOURS))
        );

        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendAccountCreatedVerificationMail(account.getEmail(), accountLang, Base64UUIDencoder.encode(token.getId()));

        taskScheduler.schedule(() -> applicationContext.getBean(TokenServiceImpl.class).resendTokenIfExists(token.getId()), Instant.now().plusSeconds(ApplicationConsts.EMAIL_VERIFICATION_TOKEN_EXPIRATION_HOURS / 2 * 60 * 60));
        taskScheduler.schedule(() -> applicationContext.getBean(TokenServiceImpl.class).deleteById(token.getId()), Instant.now().plusSeconds(ApplicationConsts.EMAIL_VERIFICATION_TOKEN_EXPIRATION_HOURS * 60 * 60));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void createTwoFactorAuthToken(Account account, String authCode) {
        tokenRepository.findByAccount_IdAndTokenType(account.getId(), TokenType.TWO_FACTOR_AUTH).ifPresent(tokenRepository::delete);

        Token token = new Token(TokenType.TWO_FACTOR_AUTH, account, LocalDateTime.now().plusMinutes(ApplicationConsts.TWO_FACTOR_AUTH_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(authCode));
        tokenRepository.save(token);
        mailService.send2FAuthenticationCodeMail(account.getEmail(), Locale.forLanguageTag(account.getLanguage()), authCode);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY, readOnly = true, transactionManager = "mokTransactionManager")
    public Token getValidTokenOfType(UUID id, TokenType type) {
        Token token = tokenRepository.findByIdAndTokenType(id, type).orElseThrow(TokenNotFoundException::new);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        return token;
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void delete(Token token) {
        tokenRepository.delete(token);
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = true, transactionManager = "mokTransactionManager")
    @Override
    public List<Token> findAllByAccountId(UUID accountId) {
        return tokenRepository.findAllByAccount_Id(accountId);
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void deleteAll(List<Token> tokens) {
        tokenRepository.deleteAll(tokens);
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void deleteTokenOfType(Account account, TokenType tokenType) {
        tokenRepository.getTokenByAccountAndTokenType(account, tokenType).ifPresent(tokenRepository::delete);
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void createOneTimePasswordToken(Account account, @Sensitive String password) {
        Token token = new Token(TokenType.ONE_TIME_PASSWORD, account, LocalDateTime.now().plusMinutes(ApplicationConsts.ONE_TIME_PASSWORD_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(password));
        tokenRepository.save(token);

        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendOneTimePasswordMail(account.getEmail(), accountLang, password);
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void createUnblockAfterInactivityToken(Account account) {
        tokenRepository.findByAccount_IdAndTokenType(account.getId(), TokenType.UNBLOCK_ACCOUNT).ifPresent(tokenRepository::delete);
        Token token = new Token(TokenType.UNBLOCK_ACCOUNT, account, LocalDateTime.now().plusHours(ApplicationConsts.UNBLOCK_AFTER_INACTIVITY_EXPIRATION_HOURS));
        tokenRepository.save(token);
        mailService.sendAccountUnblockAfterInactivityMail(account.getEmail(), Locale.forLanguageTag(account.getLanguage()),
                Base64UUIDencoder.encode(token.getId()));
    }


    @Transactional(propagation = Propagation.MANDATORY, readOnly = true, transactionManager = "mokTransactionManager")
    @Override
    public Token findValidTokenByAccountIdAndTokenType(UUID accountId, TokenType type) {
        Token token = tokenRepository.findByAccount_IdAndTokenType(accountId, type).orElseThrow(TokenNotFoundException::new);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        return token;
    }

    @Transactional(propagation = Propagation.MANDATORY, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void deleteById(UUID tokenId){
        tokenRepository.deleteById(tokenId);
    }
}
