package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.AccountAttribute;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.LoginAttempt;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.preconditionfailed.PreconditionFailedException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api.AccountController;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders.Base64UUIDencoder;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.AccountAttributeMapper;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.AccountMapper;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.LocationMapper;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.LoginAttemptMapper;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "mokTransactionManager")
@MethodCallLogged
public class AccountControllerImpl implements AccountController {

    private final AccountService accountService;

    private static final String ACCOUNT_CREATE_URL = "%s/api/accounts/%s";

    @Override
    public ResponseEntity<Void> createCandidateAccount(String language, AccountCreateCandidateDTO accountCreateCandidateDTO) {
        Account account = AccountMapper.INSTANCE.toAccount(accountCreateCandidateDTO, language);
        Account createdAccount = accountService.createCandidateAccount(account, accountCreateCandidateDTO.location());
        String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(ACCOUNT_CREATE_URL.formatted(rootUrl, createdAccount.getId()))).build();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<List<AccountOutputDTO>> findAll(String email, RoleName roleName) {
        List<Account> accounts = accountService.findAll(email, roleName);
        return accounts.isEmpty() ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(accounts.stream().map(AccountMapper.INSTANCE::toAccountOutputDTO).toList());
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<Void> createAccountWithRoles(AccountCreateWithRolesDTO accountCreateWithRolesDTO) {
        Account account = AccountMapper.INSTANCE.toAccount(accountCreateWithRolesDTO, "en");
        Account createdAccount = accountService.createAccountWithRoles(account, accountCreateWithRolesDTO.roleNames());
        String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(ACCOUNT_CREATE_URL.formatted(rootUrl, createdAccount.getId()))).build();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<AccountOutputDTO> findById(UUID id) {
        Account account = accountService.findById(id);
        AccountOutputDTO accountOutputDTO = AccountMapper.INSTANCE.toAccountOutputDTO(account);
        return ResponseEntity.ok().eTag(accountOutputDTO.obtainEtag()).body(accountOutputDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<AccountOutputSelfDTO> findSelf(){
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        Account user = accountService.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        AccountOutputSelfDTO accountOutputSelfDTO = AccountMapper.INSTANCE.toAccountOutputSelfDTO(user);
        return ResponseEntity.ok().eTag(accountOutputSelfDTO.obtainEtag()).body(accountOutputSelfDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<List<LoginAttemptDTO>> findSelfLoginAttempts() {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        Account user = accountService.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        List<LoginAttempt> loginAttempts = accountService.getLoginAttemptsByAccountId(user.getId());
        return ResponseEntity.ok(LoginAttemptMapper.INSTANCE.mapToDTO(loginAttempts));
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<List<LoginAttemptDTO>> findLoginAttempts(UUID id) {
        return ResponseEntity.ok(LoginAttemptMapper.INSTANCE.mapToDTO(accountService.getLoginAttemptsByAccountId(id)));
    }

    @Override
    public ResponseEntity<List<AccountAttributeDTO>> findSelfAttributes() {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        List<AccountAttribute> accountAttributes = accountService.getAccountAttributes(login);
        List<AccountAttributeDTO> dtos = accountAttributes.stream()
                .map(AccountAttributeMapper.INSTANCE::toAccountAttributeDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<Void> requestEmailUpdate(AccountUpdateEmailDTO accountUpdateEmailDTO) {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        accountService.requestEmailUpdate(login, accountUpdateEmailDTO.newEmail());
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> updateEmail(String tokenId) {
        UUID tokenUUID = Base64UUIDencoder.decode(tokenId);
        accountService.updateEmail(tokenUUID);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> revokeEmailUpdate(String tokenId) {
        UUID tokenUUID = Base64UUIDencoder.decode(tokenId);
        accountService.revokeEmailUpdate(tokenUUID);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<Void> updateEmailByAdmin(UUID id, AccountUpdateEmailDTO accountUpdateEmailDTO) {
        accountService.updateEmailByAdmin(id, accountUpdateEmailDTO.newEmail());
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> requestPasswordReset(String login) {
        accountService.requestPasswordReset(login);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> resetPassword(AccountUpdatePasswordDTO accountUpdatePasswordDTO) {
        UUID tokenId = Base64UUIDencoder.decode(accountUpdatePasswordDTO.token());
        accountService.updatePasswordWithToken(
                tokenId,
                accountUpdatePasswordDTO.password()
        );
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ResponseEntity<Void> changePassword(UUID id, AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO) {
        accountService.changePassword(
                id,
                accountChangePasswordByAdminDTO.password());
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<Void> changeSelfPassword(AccountChangeSelfPasswordDTO accountChangeSelfPasswordDTO) {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();

        accountService.changePassword(
                login,
                accountChangeSelfPasswordDTO.oldPassword(),
                accountChangeSelfPasswordDTO.newPassword());

        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<Void> blockAccount(UUID id) {
        accountService.blockAccount(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> verifyEmail(String tokenId) {
        UUID tokenUUID = Base64UUIDencoder.decode(tokenId);
        accountService.verifyEmail(tokenUUID);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<Void> unblockAccount(UUID id) {
        accountService.unblockAccount(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<Void> enable2fa() {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        accountService.updateTwoFactorAuthentication(login, true);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<Void> disable2fa() {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        accountService.updateTwoFactorAuthentication(login, false);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<AccountOutputDTO> addRoleToAccount(UUID id, RoleName roleName) {
        Account account = accountService.addRoleToAccount(id, roleName);
        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputDTO(account));
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<AccountOutputDTO> removeRoleFromAccount(UUID id, RoleName roleName) {
        Account account = accountService.removeRoleFromAccount(id, roleName);
        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputDTO(account));
    }

    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<AccountOutputSelfDTO> updateSelfAccountData(String ifMatch, AccountUpdateSelfInfoDTO accountUpdateSelfInfoDTO) {
        String etag = accountUpdateSelfInfoDTO.obtainEtag();

        if (!etag.equals(ifMatch.replace("\"", ""))) {
            throw new PreconditionFailedException();
        }
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        Account account = AccountMapper.INSTANCE.toAccount(accountUpdateSelfInfoDTO);
        Account updatedAccount = accountService.updateAccountData(login, account);

        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputSelfDTO(updatedAccount));
    }

    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<AccountOutputSelfDTO> changeLanguage(AccountUpdateLanguageDTO accountUpdateLanguageDTO) {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        Account updatedAccount = accountService.updateLang(accountUpdateLanguageDTO.language(), login);
        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputSelfDTO(updatedAccount));
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<AccountOutputDTO> updateAnyAccountData(String ifMatch, AccountUpdateInfoDTO accountUpdateInfoDTO) {
        String etag = accountUpdateInfoDTO.obtainEtag();

        if (!etag.equals(ifMatch.replace("\"", ""))) {
            throw new PreconditionFailedException();
        }
        Account account = AccountMapper.INSTANCE.toAccount(accountUpdateInfoDTO);
        Account updatedAccount = accountService.updateAccountData(accountUpdateInfoDTO.id(), account);

        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputDTO(updatedAccount));
    }

    @Override
    public ResponseEntity<List<LocationOutputDTO>> findAllLocations() {
        return ResponseEntity.ok(accountService.getAllLocations().stream().map(LocationMapper.INSTANCE::toLocationOutputDTO).toList());
    }

    @Override
    public ResponseEntity<Void> updateSelfAttribute(AccountAttributeDTO accountAttributeDTO) {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        accountService.setAttribute(login, AccountAttributeMapper.INSTANCE.toAccountAttribute(accountAttributeDTO));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> unblockAfterInactivity(String tokenId) {
        UUID tokenUUID = Base64UUIDencoder.decode(tokenId);
        accountService.unblockAfterInactivity(tokenUUID);
        return ResponseEntity.noContent().build();
    }
}
