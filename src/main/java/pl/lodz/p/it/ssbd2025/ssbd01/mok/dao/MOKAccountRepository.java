package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.List;
import java.util.UUID;

public interface MOKAccountRepository extends JpaRepository<Account, UUID> {
    List<Account> findAllByEmailContains(String email);
    List<Account> findAllByRoles_RoleName(RoleName roleName);
    List<Account> findByEmailContainsAndRoles_RoleName(String email, RoleName roleName);
}

