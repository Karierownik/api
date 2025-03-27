package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.AccountMapper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @GetMapping
    public ResponseEntity<List<AccountOutputDTO>> getAll() {
        List<Account> accounts = accountService.findAll();
        Set<Role> roles = accounts.get(0).getRoles();
        return accounts.isEmpty() ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(accounts.stream().map(AccountMapper::toAccountOutputDTO).toList());
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<AccountOutputDTO> getByUsername(@PathVariable String username) {
        Account account = accountService.findByUsername(username);
        return ResponseEntity.ok(AccountMapper.toAccountOutputDTO(account));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountOutputDTO> getById(@PathVariable UUID id) {
        Account account = accountService.findById(id);
        return ResponseEntity.ok(AccountMapper.toAccountOutputDTO(account));
    }

    @GetMapping("/role/{roleName}")
    public ResponseEntity<List<AccountOutputDTO>> getByRole(@PathVariable RoleName roleName) {
        List<Account> accounts = accountService.findAllByRole(roleName);
        return accounts.isEmpty() ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(accounts.stream().map(AccountMapper::toAccountOutputDTO).toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        accountService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
