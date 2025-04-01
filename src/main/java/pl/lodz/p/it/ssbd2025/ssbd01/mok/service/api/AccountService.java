package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.List;
import java.util.UUID;

public interface AccountService {

    Account create(String login, String password, String email, String firstName, String lastName, String language, RoleName role);

    List<Account> findAll();

    List<Account> findAllByRole(RoleName roleName);

    Account findById(UUID id);

    Account findByUsername(String login);

    Account updateAccountData(UUID id, Account updatedFields);
}
