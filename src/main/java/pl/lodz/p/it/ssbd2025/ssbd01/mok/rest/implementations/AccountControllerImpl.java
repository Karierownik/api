package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api.AccountController;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.AccountMapper;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AccountControllerImpl implements AccountController {
    private final AccountService accountService;

    private final String accountCreateUrl = "%s/api/accounts/%s";

    @Override
    public ResponseEntity<Void> createCandidate(String language, AccountCreateDTO accountCreateDTO) {
        Account createdAccount = accountService.create(
                accountCreateDTO.getLogin(),
                accountCreateDTO.getPassword(),
                accountCreateDTO.getEmail(),
                accountCreateDTO.getFirstName(),
                accountCreateDTO.getLastName(),
                language.substring(0,2),
                RoleName.CANDIDATE
        );
        String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(accountCreateUrl.formatted(rootUrl, createdAccount.getId()))).build();
    }

    @Override
    public ResponseEntity<Void> createAccount(RoleName roleName, AccountCreateDTO accountCreateDTO) {
        Account createdAccount = accountService.create(
                accountCreateDTO.getLogin(),
                accountCreateDTO.getPassword(),
                accountCreateDTO.getEmail(),
                accountCreateDTO.getFirstName(),
                accountCreateDTO.getLastName(),
                "en",
                roleName
        );
        String rootUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        return ResponseEntity.created(URI.create(accountCreateUrl.formatted(rootUrl, createdAccount.getId()))).build();
    }

    public ResponseEntity<List<AccountOutputDTO>> getAll() {
        List<Account> accounts = accountService.findAll();
        return accounts.isEmpty() ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(accounts.stream().map(AccountMapper::toAccountOutputDTO).toList());
    }

    public ResponseEntity<AccountOutputDTO> getByUsername(String username) {
        Account account = accountService.findByUsername(username);
        return ResponseEntity.ok(AccountMapper.toAccountOutputDTO(account));
    }

    public ResponseEntity<AccountOutputDTO> getById(UUID id) {
        Account account = accountService.findById(id);
        return ResponseEntity.ok(AccountMapper.toAccountOutputDTO(account));
    }

    public ResponseEntity<List<AccountOutputDTO>> getByRole(RoleName roleName) {
        List<Account> accounts = accountService.findAllByRole(roleName);
        return accounts.isEmpty() ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(accounts.stream().map(AccountMapper::toAccountOutputDTO).toList());
    }

    @Override
    public ResponseEntity<AccountOutputDTO> updateAccountData(AccountUpdateInfoDTO accountUpdateInfoDTO) {
        Account account = AccountMapper.toAccount(accountUpdateInfoDTO);
        Account updatedAccount = accountService.updateAccountData(accountUpdateInfoDTO.getId(), account);
        return ResponseEntity.ok(AccountMapper.toAccountOutputDTO(updatedAccount));
    }

}
