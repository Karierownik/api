package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api;

import org.springframework.security.access.prepost.PreAuthorize;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface AccountService {

    @PreAuthorize("hasAnyRole('ADMIN')")
    List<Account> findAll(String email, RoleName roleName);

    @PreAuthorize("isAnonymous()")
    Account createCandidateAccount(Account account, String locationName);

    @PreAuthorize("hasAnyRole('ADMIN')")
    Account createAccountWithRoles(Account account, Set<RoleName> roleNames);

    @PreAuthorize("isAuthenticated()")
    List<AccountAttribute> getAccountAttributes(String login);

    @PreAuthorize("hasAnyRole('ADMIN')")
    Account findById(UUID id);

    @PreAuthorize("permitAll()")
    Optional<Account> findByLogin(String login);

    @PreAuthorize("hasAnyRole('ADMIN')")
    Account updateAccountData(UUID id, Account updatedFields);

    @PreAuthorize("isAuthenticated()")
    Account updateAccountData(String login, Account updatedFields);

    @PreAuthorize("isAuthenticated()")
    void requestEmailUpdate(String login, String newEmail);

    @PreAuthorize("permitAll()")
    void updateEmail(UUID tokenId);

    @PreAuthorize("permitAll()")
    void revokeEmailUpdate(UUID tokenId);

    @PreAuthorize("hasAnyRole('ADMIN')")
    void updateEmailByAdmin(UUID id, String newEmail);

    @PreAuthorize("isAnonymous()")
    void requestPasswordReset(String login);

    @PreAuthorize("isAnonymous()")
    void updatePasswordWithToken(UUID tokenId, String password);

    @PreAuthorize("hasAnyRole('ADMIN')")
    void changePassword(UUID id, String newPassword);

    @PreAuthorize("isAuthenticated()")
    void changePassword(String login, String oldPassword, String newPassword);

    @PreAuthorize("permitAll()")
    void changePassword(String login, String newPassword);

    @PreAuthorize("hasAnyRole('ADMIN')")
    void blockAccount(UUID id);

    @PreAuthorize("hasAnyRole('ADMIN')")
    void unblockAccount(UUID id);

    @PreAuthorize("isAuthenticated()")
    void updateTwoFactorAuthentication(String login, boolean twoFactorAuthentication);

    @PreAuthorize("hasAnyRole('ADMIN')")
    Account addRoleToAccount(UUID id, RoleName roleName);

    @PreAuthorize("hasAnyRole('ADMIN')")
    Account removeRoleFromAccount(UUID id, RoleName roleName);

    @PreAuthorize("isAnonymous()")
    void verifyEmail(UUID tokenUUID);

    @PreAuthorize("hasAnyRole('SYSTEM')")
    void removeUnverifiedAccounts(int unverifiedDeletionDays);

    @PreAuthorize("hasAnyRole('SYSTEM')")
    void removeExpiredTemporaryBlocks();

    @PreAuthorize("isAuthenticated()")
    List<LoginAttempt> getLoginAttemptsByAccountId(UUID id);

    @PreAuthorize("isAnonymous()")
    Account updateLang(String lang, Account account);

    @PreAuthorize("isAuthenticated()")
    Account updateLang(String lang, String login);

    @PreAuthorize("isAnonymous()")
    List<Location> getAllLocations();

    @PreAuthorize("isAnonymous()")
    Optional<Account> findByEmail(String email);

    @PreAuthorize("isAuthenticated()")
    void setAttribute(String login, AccountAttribute attribute);

    @PreAuthorize("isAnonymous()")
    void unblockAfterInactivity(UUID tokenId);

    @PreAuthorize("hasAnyRole('SYSTEM')")
    void blockInactiveAccounts(int withoutActivityBlockDays);
}
