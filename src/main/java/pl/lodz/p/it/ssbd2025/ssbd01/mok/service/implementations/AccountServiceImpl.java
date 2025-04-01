package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.mok.RoleNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.AccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.UserRoleRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRED)
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    public Account create(String login, String password, String email, String firstName, String lastName, String language, RoleName roleName) {
        Account account = new Account(login, password, email, firstName, lastName, language);
        Role role = userRoleRepository.findByRoleName(roleName).orElseThrow(() -> new RuntimeException("Role not found"));
        account.getRoles().add(role);
        //todo add exception for duplicated login
        return accountRepository.saveAndFlush(account);
    }

    @Override
    public List<Account> findAll(String email, RoleName roleName) {
        if (email != null && roleName != null) {
            return accountRepository.findByEmailContainsAndRoles_RoleName(email, roleName);
        } else if (email != null) {
            return accountRepository.findAllByEmailContains(email);
        } else if (roleName != null) {
            return accountRepository.findAllByRoles_RoleName(roleName);
        }
        return accountRepository.findAll();
    }

    @Override
    public Account findById(UUID id) {
        return accountRepository.findById(id).orElseThrow(AccountNotFoundException::new);
    }

    @Override
    public Account updateAccountData(UUID id, Account updatedFields) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        if (updatedFields.getFirstName() != null) {
            account.setFirstName(updatedFields.getFirstName());
        }
        if (updatedFields.getLastName() != null) {
            account.setLastName(updatedFields.getLastName());
        }
        return accountRepository.saveAndFlush(account);
    }
}
