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
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api.AccountController;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders.UUIDencoder;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.AccountMapper;

import java.net.URI;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "mokTransactionManager")
public class AccountControllerImpl implements AccountController {

    private final AccountService accountService;

    private static final String ACCOUNT_CREATE_URL = "%s/api/accounts/%s";

    private final UUIDencoder uuidEncoder;

    @Override
    public ResponseEntity<Void> createBasicAccount(String language, AccountCreateBasicDTO accountCreateBasicDTO) {
        Account account = AccountMapper.INSTANCE.AccountCreateBasicDTO_ToAccount(accountCreateBasicDTO, language);
        Account createdAccount = accountService.create(account, Set.of(RoleName.CANDIDATE));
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
        Account account = AccountMapper.INSTANCE.AccountCreateWithRolesDTO_ToAccount(accountCreateWithRolesDTO, "en");
        Account createdAccount = accountService.create(account, accountCreateWithRolesDTO.getRoleNames());
        String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(ACCOUNT_CREATE_URL.formatted(rootUrl, createdAccount.getId()))).build();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<AccountOutputDTO> findById(UUID id) {
        Account account = accountService.findById(id);
        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputDTO(account));
    }

    @Override
    public ResponseEntity<AccountOutputDTO> findSelf(){
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        Account user = accountService.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputDTO(user));
    }


    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<AccountOutputDTO> updateAnyAccountData(AccountUpdateInfoDTO accountUpdateInfoDTO) {
        Account account = AccountMapper.INSTANCE.toAccount(accountUpdateInfoDTO);
        Account updatedAccount = accountService.updateAccountData(accountUpdateInfoDTO.getId(), account);
        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputDTO(updatedAccount));
    }

    @Override
    public ResponseEntity<Void> requestPasswordReset(String login) {
        accountService.requestPasswordReset(login);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> resetPassword(AccountUpdatePasswordDTO accountUpdatePasswordDTO) {
        UUID tokenId = uuidEncoder.decode(accountUpdatePasswordDTO.getToken());
        accountService.updatePasswordWithToken(
                tokenId,
                accountUpdatePasswordDTO.getPassword()
        );
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<Void> blockAccount(String login) {
        accountService.blockAccount(login);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> verifyEmail(String tokenId) {
        UUID tokenUUID = uuidEncoder.decode(tokenId);
        accountService.verifyEmail(tokenUUID);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @Override
    public ResponseEntity<Void> unblockAccount(String login) {
        accountService.unblockAccount(login);
        return ResponseEntity.noContent().build();
    }


    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ResponseEntity<AccountOutputDTO> addRoleToAccount(UUID id, RoleName roleName) {
        Account account = accountService.addRoleToAccount(id, roleName);
        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputDTO(account));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ResponseEntity<AccountOutputDTO> removeRoleFromAccount(UUID id, RoleName roleName) {
        Account account = accountService.removeRoleFromAccount(id, roleName);
        return ResponseEntity.ok(AccountMapper.INSTANCE.toAccountOutputDTO(account));
    }
}
