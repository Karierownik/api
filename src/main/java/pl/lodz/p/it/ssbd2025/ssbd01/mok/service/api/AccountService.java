package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.LoginAttempt;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface AccountService {

    List<Account> findAll(String email, RoleName roleName);

    Account createCandidateAccount(Account account, String locationName);

    Account createAccountWithRoles(Account account, Set<RoleName> roleNames);

    Account findById(UUID id);

    Optional<Account> findByLogin(String login);

    Account updateAccountData(UUID id, Account updatedFields);

    Account updateAccountData(String login, Account updatedFields);

    void requestEmailUpdate(String login, String newEmail);

    void updateEmail(UUID tokenId);

    void revokeEmailUpdate(UUID tokenId);

    void updateEmailByAdmin(UUID id, String newEmail);

    void requestPasswordReset(String login);

    void updatePasswordWithToken(UUID tokenId, String password);

    void changePassword(UUID id, String newPassword);

    void changePassword(String login, String oldPassword, String newPassword);

    void changePassword(String login, String newPassword);

    void blockAccount(UUID id);

    void unblockAccount(UUID id);

    void updateTwoFactorAuthentication(String login, boolean twoFactorAuthentication);

    Account addRoleToAccount(UUID id, RoleName roleName);

    Account removeRoleFromAccount(UUID id, RoleName roleName);

    void verifyEmail(UUID tokenUUID);

    void removeUnverifiedAccounts(int unverifiedDeletionDays);

    void removeExpiredTemporaryBlocks();

    List<LoginAttempt> getLoginAttemptsByAccountId(UUID id);

    Account updateLang(String lang, Account account);

    Account updateLang(String lang, String login);

    List<Location> getAllLocations();
}
