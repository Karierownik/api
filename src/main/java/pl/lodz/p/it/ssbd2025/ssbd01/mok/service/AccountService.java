package pl.lodz.p.it.ssbd2025.ssbd01.mok.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.AccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.UserRoleRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRoleRepository userRoleRepository;

    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    public List<Account> findAllByRole(RoleName roleName) {
        Role role = userRoleRepository.findByRoleName(roleName).orElseThrow(RuntimeException::new);
        return accountRepository.findByRoles_RoleName(role.getRoleName());
    }

    public Account findById(UUID id) {
        return accountRepository.findById(id).orElseThrow();
    }

    public Account findByUsername(String login) {
        return accountRepository.findByLogin(login).orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public Account save(Account account) {
        return accountRepository.save(account);
    }

    public void delete(UUID id) {
        accountRepository.deleteById(id);
    }
}
