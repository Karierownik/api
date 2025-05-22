package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Limit;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionTimedOutException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BlockedAccountExceptionBadRequest;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.InvalidPasswordException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.TokenAlreadyUsedException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.AppOptimisticLockException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountRoleNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AttributeNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.RoleNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.*;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.TokenService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.formatters.LocationFormatter;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.AccountMapper;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@MethodCallLogged
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
public class AccountServiceImpl implements AccountService {

    private final MOKAccountRepository mokAccountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final MOKLocationRepository mokLocationRepository;
    private final MailService mailService;
    private final MOKLoginAttemptRepository mOKLoginAttemptRepository;
    private final MOKAccountAttributeRepository mokAccountAttributeRepository;
    private final MOKAttributeRepository mOKAttributeRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Retryable(
            retryFor = {
                    TransactionTimedOutException.class,
                    DataIntegrityViolationException.class,
            },
            maxAttemptsExpression = "${retry.max.attempts}",
            backoff = @Backoff(delayExpression = "${retry.max.delay}")
    )
    @Override
    public Account createCandidateAccount(Account account, String locationName) {

        if (locationName != null && !locationName.isBlank()) {
            String unifiedLocationName = LocationFormatter.unifyLocationName(locationName);
            Location location = mokLocationRepository.findByName(unifiedLocationName)
                    .orElseGet(() -> {
                        Location newLocation = new Location(unifiedLocationName);
                        // should throw DataIntegrityViolationException if name already exists
                        return mokLocationRepository.saveAndFlush(newLocation);
                    });
            account.setLocation(location);
        }

        Account createdAccount = createAccount(account, Set.of(RoleName.CANDIDATE));
        tokenService.createActivationToken(createdAccount);
        return createdAccount;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account createAccountWithRoles(Account account, Set<RoleName> roleNames) {
        account.setVerified(true);
        String savedPasswordForUser = account.getPasswordHash(); // raw password for email
        Account createdAccount = createAccount(account, roleNames);
        Locale accountLang = Locale.forLanguageTag(createdAccount.getLanguage());
        mailService.sendAccountCreatedInfoMail(createdAccount.getEmail(), accountLang, createdAccount.getLogin(), savedPasswordForUser, createdAccount.getFirstName(), createdAccount.getLastName());

        return createdAccount;
    }

    private Account createAccount(Account account, Set<RoleName> roleNames) {
        for (RoleName roleName : roleNames) {
            Role role = roleRepository.findByRoleName(roleName).orElseThrow(RoleNotFoundException::new);
            account.getRoles().add(role);
        }
        account.setPasswordHash(passwordEncoder.encode(account.getPasswordHash()));
        account.setPasswordChangeRequired(true);
        try {
            return mokAccountRepository.saveAndFlush(account);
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
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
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

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
    @Override
    public List<AccountAttribute> getAccountAttributes(String login) {
        return mokAccountAttributeRepository.findByAccount_Login(login);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
    @Override
    public Account findById(UUID id) {
        return mokAccountRepository.findById(id).orElseThrow(AccountNotFoundException::new);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
    @Override
    public Optional<Account> findByLogin(String login) {
        return mokAccountRepository.findByLogin(login);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account updateAccountData(String login, Account updatedFields) {
        Account account = mokAccountRepository.findByLogin(login)
                .orElseThrow(AccountNotFoundException::new);

        if (!account.equalsVersion(updatedFields)) {
            throw new AppOptimisticLockException();
        }
        AccountMapper.INSTANCE.updateAccount(updatedFields, account);
        return mokAccountRepository.saveAndFlush(account);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account updateAccountData(UUID id, Account updatedFields) {
        Account account = mokAccountRepository.findById(id)
                .orElseThrow(AccountNotFoundException::new);

        if (!account.equalsVersion(updatedFields)) {
            throw new AppOptimisticLockException();
        }
        AccountMapper.INSTANCE.updateAccount(updatedFields, account);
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
        tokenService.createChangeEmailToken(account, newEmail);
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
    public void updateEmail(UUID tokenId) {
        Token token = tokenService.getValidTokenOfType(tokenId, TokenType.CHANGE_EMAIL);

        Account account = token.getAccount();
        validateAccount(account); // verify account again
        if (mokAccountRepository.findByEmail(token.getContent()).isPresent()) {
            throw new EmailAlreadyExistsException(); // in case someone else registered with this email in the meantime
        }

        tokenService.createRevokeEmailChangeToken(account, account.getEmail());
        account.setEmail(token.getContent());
        mokAccountRepository.save(account);
        tokenService.delete(token);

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
    public void revokeEmailUpdate(UUID tokenId) {
        Token token = tokenService.getValidTokenOfType(tokenId, TokenType.CHANGE_EMAIL);

        if (mokAccountRepository.findByEmail(token.getContent()).isPresent()) {
            throw new EmailAlreadyExistsException(); // in case someone else registered with this email in the meantime
        }
        Account account = token.getAccount();
        account.setEmail(token.getContent());
        mokAccountRepository.save(account);
        tokenService.delete(token);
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
    public void updateEmailByAdmin(UUID id, String newEmail) {
        Account account = mokAccountRepository.findById(id).orElseThrow(AccountNotFoundException::new);
        String oldEmail = account.getEmail();
        if (mokAccountRepository.findByEmail(newEmail).isPresent()) {
            throw new EmailAlreadyExistsException();
        }
        account.setEmail(newEmail);
        mokAccountRepository.saveAndFlush(account);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendAccountEmailUpdatedInfoMail(newEmail, oldEmail, accountLang);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void requestPasswordReset(String login) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        tokenService.deleteTokenOfType(account, TokenType.PASSWORD_RESET);
        validateAccount(account);
        tokenService.createPasswordResetToken(account);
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
    public void updatePasswordWithToken(UUID tokenId, @Sensitive String password) {
        Token token = tokenService.getValidTokenOfType(tokenId, TokenType.PASSWORD_RESET);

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
        tokenService.delete(token);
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
    public void changePassword(UUID id, @Sensitive String newPassword) {
        Account account = mokAccountRepository.findById(id).orElseThrow(AccountNotFoundException::new);
        if (passwordEncoder.matches(newPassword, account.getPasswordHash())) {
            throw new PasswordHaveBeenUsedBeforeException();
        }
        if (account.getOldPasswordHashes().stream().anyMatch(oldPasswordHash -> passwordEncoder.matches(newPassword, oldPasswordHash))) {
            throw new PasswordHaveBeenUsedBeforeException();
        }
        account.getOldPasswordHashes().add(account.getPasswordHash());
        account.setPasswordHash(passwordEncoder.encode(newPassword));
        account.setPasswordChangeRequired(true);
        mokAccountRepository.saveAndFlush(account);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendPasswordChangeMail(account.getEmail(), accountLang, account.getLogin(), newPassword);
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
    public void changePassword(String login, @Sensitive String oldPassword, @Sensitive String newPassword) {
        Account account = mokAccountRepository.findByLogin(login)
                .orElseThrow(AccountNotFoundException::new);

        if (!passwordEncoder.matches(oldPassword, account.getPasswordHash())) {
            throw new InvalidPasswordException();
        }

        if (passwordEncoder.matches(newPassword, account.getPasswordHash())) {
            throw new PasswordHaveBeenUsedBeforeException();
        }

        if (account.getOldPasswordHashes().stream().anyMatch(oldPasswordHash -> passwordEncoder.matches(newPassword, oldPasswordHash))) {
            throw new PasswordHaveBeenUsedBeforeException();
        }
        
        account.getOldPasswordHashes().add(account.getPasswordHash());
        account.setPasswordHash(passwordEncoder.encode(newPassword));
        mokAccountRepository.saveAndFlush(account);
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
    public void changePassword(String login, @Sensitive String newPassword) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        account.setPasswordChangeRequired(false);
        // Check if new password is the same as current password
        if (passwordEncoder.matches(newPassword, account.getPasswordHash())) {
            throw new PasswordHaveBeenUsedBeforeException();
        }

        // Check if new password was used before
        if (account.getOldPasswordHashes().stream().anyMatch(oldPasswordHash -> passwordEncoder.matches(newPassword, oldPasswordHash))) {
            throw new PasswordHaveBeenUsedBeforeException();
        }

        // Update password
        account.getOldPasswordHashes().add(account.getPasswordHash());
        account.setPasswordHash(passwordEncoder.encode(newPassword));
        mokAccountRepository.saveAndFlush(account);
    }


    private void validateAccount(Account account) {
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
    public void blockAccount(UUID id) {
        Account account = mokAccountRepository.findById(id).orElseThrow(AccountNotFoundException::new);
        account.setActive(false);
        mokAccountRepository.saveAndFlush(account);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendAccountBlockedMail(account.getEmail(), accountLang, account);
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
    public void unblockAccount(UUID id) {
        Account account = mokAccountRepository.findById(id).orElseThrow(AccountNotFoundException::new);
        account.setActive(true);
        mokAccountRepository.saveAndFlush(account);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendAccountUnblockedMail(account.getEmail(), accountLang, account);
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
    public void updateTwoFactorAuthentication(String login, boolean twoFactorAuthentication) {
        Account account = mokAccountRepository.findByLogin(login)
                .orElseThrow(AccountNotFoundException::new);
        account.setTwoFactorEnabled(twoFactorAuthentication);
        mokAccountRepository.saveAndFlush(account);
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
    public Account addRoleToAccount(UUID id, RoleName roleName) {
        Role role = roleRepository.findByRoleName(roleName).orElseThrow(RoleNotFoundException::new);
        Account account = mokAccountRepository.findById(id).orElseThrow(AccountNotFoundException::new);

        if (account.getRoles().contains(role)) {
            throw new RoleAlreadyAssignedException();
        }

        account.getRoles().add(role);
        mokAccountRepository.saveAndFlush(account);
        Locale accountLang = Locale.forLanguageTag(account.getLanguage());
        mailService.sendRoleAddToAccountMail(account.getEmail(), accountLang, account.getLogin(), roleName.toString());
        return account;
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
        mailService.sendRoleRemoveFromAccountMail(account.getEmail(), accountLang, account.getLogin(), roleName.toString());
        return account;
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
    public void verifyEmail(UUID tokenUUID) {
        Token token = tokenService.getValidTokenOfType(tokenUUID, TokenType.VERIFY_ACCOUNT);
        if (token.getAccount().isVerified()) {
            throw new TokenAlreadyUsedException();
        }

        Account account = token.getAccount();
        account.setVerified(true);
        mokAccountRepository.saveAndFlush(account);
        tokenService.delete(token);
        mailService.sendAccountActivatedMail(account.getEmail(), Locale.forLanguageTag(account.getLanguage()));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void removeUnverifiedAccounts(int unverifiedDeletionHours) {
        List<Account> unverifiedAccounts = mokAccountRepository.findAllByVerifiedAndCreatedAtBefore(false, LocalDateTime.now().minusHours(unverifiedDeletionHours));
        for (Account account : unverifiedAccounts) {
            Locale lang = Locale.forLanguageTag(account.getLanguage());
            mailService.sendAccountRemovedMail(account.getEmail(), lang, account.getLogin());
            List<Token> tokens = tokenService.findAllByAccountId(account.getId());
            tokenService.deleteAll(tokens);
            mokAccountRepository.delete(account);
        }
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
    public void removeExpiredTemporaryBlocks() {
        List<Account> accounts = mokAccountRepository.findAccountsByBlockedTillIsNotNullAndBlockedTillIsBefore(LocalDateTime.now());
        for (Account account : accounts) {
            account.setBlockedTill(null);
            mokAccountRepository.saveAndFlush(account);
            Locale lang = Locale.forLanguageTag(account.getLanguage());
            mailService.sendAccountTemporaryUnblockedMail(account.getEmail(), lang, account.getLogin());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
    @Override
    public List<LoginAttempt> getLoginAttemptsByAccountId(UUID id) {
        return mOKLoginAttemptRepository.getLoginAttemptByAccount_Id(id, Limit.of(10));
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
    public Account updateLang(String lang, Account account) {
        String newLang = lang.substring(0, 2);
        account.setLanguage(newLang);

        return mokAccountRepository.saveAndFlush(account);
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
    public Account updateLang(String lang, String login) {
        Account account = mokAccountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        return updateLang(lang, account);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
    @Override
    public List<Location> getAllLocations() {
        return mokLocationRepository.findAll();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
    @Override
    public Optional<Account> findByEmail(String email) {
        return mokAccountRepository.findByEmail(email);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public void setAttribute(String login, AccountAttribute attribute) {
        String attributeName = attribute.getAttribute().getName();
        String value = attribute.getValue();

        Attribute foundAttribute = mOKAttributeRepository
                .findByName(attributeName)
                .orElseThrow(AttributeNotFoundException::new);

        Account foundAccount = mokAccountRepository
                .findByLogin(login)
                .orElseThrow(AccountNotFoundException::new);

        AccountAttributeId id = new AccountAttributeId(foundAccount.getId(), foundAttribute.getId());

        Optional<AccountAttribute> existingAttributeOpt = mokAccountAttributeRepository.findById(id);

        AccountAttribute accountAttribute = existingAttributeOpt
                .map(existing -> {
                    existing.setValue(value);
                    return existing;
                })
                .orElseGet(() -> new AccountAttribute(foundAccount, foundAttribute, value));

        mokAccountAttributeRepository.saveAndFlush(accountAttribute);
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
    public void unblockAfterInactivity(UUID tokenId) {
        Token token = tokenService.getValidTokenOfType(tokenId, TokenType.UNBLOCK_ACCOUNT);
        Account account = token.getAccount();
        if (!account.isBlockedForInactivity()) {
            throw new TokenAlreadyUsedException();
        }
        account.setBlockedForInactivity(false);
        mokAccountRepository.saveAndFlush(account);
        tokenService.delete(token);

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
    public void blockInactiveAccounts(int withoutActivityBlockDays) {
        mokAccountRepository
                .findAllByLastSucessfulLoginIsBefore(LocalDateTime.now().minusDays(withoutActivityBlockDays))
                .forEach(account -> account.setBlockedForInactivity(true));
    }
}
