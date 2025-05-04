package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BlockedAccountException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.TokenAlreadyUsedException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.TokenExpiredException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.TokenWrongTypeException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountRoleNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.RoleNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.TokenNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.RoleRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.TokenRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders.Base64UUIDencoder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
public class AccountServiceImpl implements AccountService {

    private final MOKAccountRepository mokAccountRepository;
    private final RoleRepository roleRepository;
    private final MailService mailService;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final TaskScheduler taskScheduler;

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account createCandidateAccount(Account account) {
        Role role = roleRepository.findByRoleName(RoleName.CANDIDATE).orElseThrow(RoleNotFoundException::new);
        account.getRoles().add(role);
        account.setPasswordHash(passwordEncoder.encode(account.getPasswordHash()));
        Account createdAccount;
        try {
            createdAccount = mokAccountRepository.saveAndFlush(account);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException eCause) {
                String constraintName = eCause.getConstraintName();
                if (constraintName != null && constraintName.contains("email")) {
                    throw new EmailAlreadyExistsException();
                } else if (constraintName != null && constraintName.contains("login")) {
                    throw new LoginAlreadyExistsException();
                }
            }
            throw e;
        }
        Token token = new Token(TokenType.ACTIVATE_ACCOUNT, createdAccount, LocalDateTime.now().plusHours(ApplicationConsts.EMAIL_VERIFICATION_TOKEN_EXPIRATION_HOURS));
        tokenRepository.save(token);

        Locale accountLang = Locale.forLanguageTag(createdAccount.getLanguage());
        Thread.ofVirtual().start(() -> mailService.sendAccountCreatedVerificationMail(createdAccount.getEmail(), accountLang, Base64UUIDencoder.encode(token.getId())));

        taskScheduler.schedule(() -> resendTokenIfExists(token.getId()), Instant.now().plusSeconds(ApplicationConsts.EMAIL_VERIFICATION_TOKEN_EXPIRATION_HOURS / 2 * 60 * 60));
        taskScheduler.schedule(() -> tokenRepository.deleteById(token.getId()), Instant.now().plusSeconds(ApplicationConsts.EMAIL_VERIFICATION_TOKEN_EXPIRATION_HOURS * 60 * 60));

        return createdAccount;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account createAccountWithRoles(Account account, Set<RoleName> roleNames) {
        for (RoleName roleName : roleNames) {
            Role role = roleRepository.findByRoleName(roleName).orElseThrow(RoleNotFoundException::new);
            account.getRoles().add(role);
        }
        String savedPasswordForUser = account.getPasswordHash(); // raw password for email
        account.setPasswordHash(passwordEncoder.encode(account.getPasswordHash()));
        account.setVerified(true);
        Account createdAccount;
        try {
            createdAccount = mokAccountRepository.saveAndFlush(account);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException eCause) {
                String constraintName = eCause.getConstraintName();
                if (constraintName != null && constraintName.contains("email")) {
                    throw new EmailAlreadyExistsException();
                } else if (constraintName != null && constraintName.contains("login")) {
                    throw new LoginAlreadyExistsException();
                }
            }
            throw e;
        }
        Locale accountLang = Locale.forLanguageTag(createdAccount.getLanguage());
        Thread.ofVirtual().start(() -> mailService.sendAccountCreatedInfoMail(createdAccount.getEmail(), accountLang, createdAccount.getLogin(), savedPasswordForUser, createdAccount.getFirstName(), createdAccount.getLastName()));

        return createdAccount;
    }

    @Override
    public List<Account> findAll(String email, RoleName roleName) {
        if (email != null && roleName != null) {
            return mokAccountRepository.findByEmailContainsAndRoles_RoleName(email, roleName);
        } else if (email != null) {
            return mokAccountRepository.findAllByEmailContains(email);
        } else if (roleName != null) {
            return mokAccountRepository.findAllByRoles_RoleName(roleName);
        }
        return mokAccountRepository.findAll();
    }

    @Override
    public Account findById(UUID id) {
        return mokAccountRepository.findById(id).orElseThrow(AccountNotFoundException::new);
    }

    @Override
    public Optional<Account> findByLogin(String login) {
        return mokAccountRepository.findByLogin(login);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account updateAccountData(UUID id, Account updatedFields) {
        Account account = mokAccountRepository.findById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        if (updatedFields.getFirstName() != null) {
            account.setFirstName(updatedFields.getFirstName());
        }
        if (updatedFields.getLastName() != null) {
            account.setLastName(updatedFields.getLastName());
        }
        return mokAccountRepository.saveAndFlush(account);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void requestEmailUpdate(String login, String newEmail) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        validateAccount(account); //check if account is active, verified and not blocked
        if (mokAccountRepository.findByEmail(newEmail).isPresent()) {
            throw new EmailAlreadyExistsException(); // do not allow to request change email
        }
        Token token = new Token(newEmail, TokenType.CHANGE_EMAIL, account, LocalDateTime.now().plusMinutes(ApplicationConsts.EMAIL_CHANGE_TOKEN_EXPIRATION_MINUTES));
        tokenRepository.saveAndFlush(token);

        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        Thread.ofVirtual().start(() -> mailService.sendEmailUpdateMail(newEmail, accountLang, Base64UUIDencoder.encode(token.getId())));
        System.out.println("Account email request email" + token.getAccount().getEmail());
        taskScheduler.schedule(() -> resendTokenIfExists(token.getId(), newEmail), Instant.now().plusSeconds(ApplicationConsts.EMAIL_CHANGE_TOKEN_EXPIRATION_MINUTES / 2 * 60));
        taskScheduler.schedule(() -> tokenRepository.deleteById(token.getId()), Instant.now().plusSeconds(ApplicationConsts.EMAIL_CHANGE_TOKEN_EXPIRATION_MINUTES * 60));
    }

    private void resendTokenIfExists(UUID tokenId, String newEmail) {
        Token token = tokenRepository.findById(tokenId).orElseThrow(TokenNotFoundException::new);
        Locale accountLang = Locale.forLanguageTag(token.getAccount().getLanguage());
        mailService.sendEmailUpdateMail(newEmail, accountLang, Base64UUIDencoder.encode(token.getId()));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void updateEmail(UUID tokenId) {
        Token token = tokenRepository.findById(tokenId).orElseThrow(TokenNotFoundException::new);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        if (!token.getTokenType().equals(TokenType.CHANGE_EMAIL)) {
            throw new TokenWrongTypeException();
        }

        Account account = token.getAccount();
        validateAccount(account); // verify account again
        if (mokAccountRepository.findByEmail(token.getContent()).isPresent()) {
            throw new EmailAlreadyExistsException(); // in case someone else registered with this email in the meantime
        }
        System.out.println("Account email request email" + token.getAccount().getEmail());
        String oldEmail = account.getEmail();
        account.setEmail(token.getContent());
        mokAccountRepository.save(account);
        tokenRepository.delete(token);

        // Send email to old email address
        Token tokenOldEmail = new Token(oldEmail, TokenType.CHANGE_EMAIL, account, LocalDateTime.now().plusHours(ApplicationConsts.REVOKE_EMAIL_CHANGE_TOKEN_EXPIRATION_HOURS));
        tokenRepository.saveAndFlush(tokenOldEmail);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        Thread.ofVirtual().start(() -> mailService.sendEmailRevokeMail(oldEmail, accountLang, Base64UUIDencoder.encode(tokenOldEmail.getId())));
        taskScheduler.schedule(() -> tokenRepository.deleteById(token.getId()), Instant.now().plusSeconds(ApplicationConsts.REVOKE_EMAIL_CHANGE_TOKEN_EXPIRATION_HOURS * 60 * 60));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void revokeEmailUpdate(UUID tokenId) {
        Token token = tokenRepository.findById(tokenId).orElseThrow(TokenNotFoundException::new);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        if (!token.getTokenType().equals(TokenType.CHANGE_EMAIL)) {
            throw new TokenWrongTypeException();
        }
        if (mokAccountRepository.findByEmail(token.getContent()).isPresent()) {
            throw new EmailAlreadyExistsException(); // in case someone else registered with this email in the meantime
        }
        Account account = token.getAccount();
        account.setEmail(token.getContent());
        mokAccountRepository.save(account);
        tokenRepository.delete(token);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void requestPasswordReset(String login) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        validateAccount(account);
        Token token = new Token(TokenType.PASSWORD_RESET, account, LocalDateTime.now().plusMinutes(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES));
        tokenRepository.save(token);

        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        Thread.ofVirtual().start(() -> mailService.sendPasswordResetMail(account.getEmail(), accountLang, Base64UUIDencoder.encode(token.getId())));

        taskScheduler.schedule(() -> resendTokenIfExists(token.getId()), Instant.now().plusSeconds(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES / 2 * 60));
        taskScheduler.schedule(() -> tokenRepository.deleteById(token.getId()), Instant.now().plusSeconds(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES * 60));
    }

    private void resendTokenIfExists(UUID tokenId) {
        Token token = tokenRepository.findById(tokenId).orElseThrow(TokenNotFoundException::new);
        Locale accountLang = Locale.forLanguageTag(token.getAccount().getLanguage());
        mailService.sendPasswordResetMail(token.getAccount().getEmail(), accountLang, Base64UUIDencoder.encode(token.getId()));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void updatePasswordWithToken(UUID tokenId, String password) {
        Token token = tokenRepository.findById(tokenId).orElseThrow(TokenNotFoundException::new);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        if (!token.getTokenType().equals(TokenType.PASSWORD_RESET)) {
            throw new TokenWrongTypeException();
        }

        Account account = token.getAccount();
        validateAccount(account);

        if (passwordEncoder.matches(password, account.getPasswordHash())) {
            throw new PasswordHaveBeenUsedBeforeException();
        }
        if (account.getOldPasswordHashes().stream().anyMatch(oldPasswordHash -> passwordEncoder.matches(password, oldPasswordHash))) {
            throw new PasswordHaveBeenUsedBeforeException();
        }

        account.getOldPasswordHashes().add(account.getPasswordHash());
        account.setPasswordHash(passwordEncoder.encode(password));
        mokAccountRepository.save(account);
        tokenRepository.delete(token);
    }

    private void validateAccount(Account account) {
        if (!account.isActive()) {
            throw new AccountInactiveException();
        }
        if (!account.isVerified()) {
            throw new AccountNotVerifiedException();
        }
        if (account.getBlockedTill() != null && account.getBlockedTill().isAfter(LocalDateTime.now())) {
            throw new BlockedAccountException();
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void blockAccount(String login) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        account.setActive(false);
        mokAccountRepository.saveAndFlush(account);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        Thread.ofVirtual().start(() -> mailService.sendAccountBlockedMail(account.getEmail(), accountLang, account));
    }

    @Override
    public void unblockAccount(String login) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        account.setActive(true);
        mokAccountRepository.saveAndFlush(account);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        Thread.ofVirtual().start(() -> mailService.sendAccountUnblockedMail(account.getEmail(), accountLang, account));
    }


    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @Override
    public Account addRoleToAccount(UUID id, RoleName roleName) {
        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(RoleNotFoundException::new);
        Account account = mokAccountRepository.findById(id)
                .orElseThrow(AccountNotFoundException::new);
        if (account.getRoles().contains(role)) {
            throw new RoleAlreadyAssignedException();
        }

        account.getRoles().add(role);
        mokAccountRepository.saveAndFlush(account);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        Thread.ofVirtual().start(() -> mailService.sendRoleAddToAccountMail(account.getEmail(), accountLang, account.getLogin(), roleName.toString()));
        return account;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Retryable(
            retryFor = ObjectOptimisticLockingFailureException.class,
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @Override
    public Account removeRoleFromAccount(UUID id, RoleName roleName) {
        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(RoleNotFoundException::new);
        Account account = mokAccountRepository.findById(id)
                .orElseThrow(AccountNotFoundException::new);
        if (!account.getRoles().contains(role)) {
            throw new AccountRoleNotFoundException();
        }
        if (account.getRoles().size() == 1) {
            throw new LastRoleRemovalException();
        }
        account.getRoles().remove(role);
        mokAccountRepository.saveAndFlush(account);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        Thread.ofVirtual().start(() -> mailService.sendRoleRemoveFromAccountMail(account.getEmail(), accountLang, account.getLogin(), roleName.toString()));
        return account;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void verifyEmail(UUID tokenUUID) {
        Token token = tokenRepository.findById(tokenUUID).orElseThrow(TokenNotFoundException::new);

        if (!token.getTokenType().equals(TokenType.ACTIVATE_ACCOUNT)) {
            throw new TokenWrongTypeException();
        }
        if (token.getAccount().isVerified()) {
            throw new TokenAlreadyUsedException();
        }
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        Account account = token.getAccount();
        account.setVerified(true);
        mokAccountRepository.saveAndFlush(account);
        tokenRepository.delete(token);
    }
}
