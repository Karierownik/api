package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "mokTransactionManager")
public interface MOKAccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByLogin(String login);

    Optional<Account> findByEmail(String email);

    List<Account> findAllByEmailContains(String email);

    List<Account> findAllByRoles_RoleName(RoleName roleName);

    List<Account> findByEmailContainsAndRoles_RoleName(String email, RoleName roleName);

    List<Account> findAllByVerified(boolean verified);

    List<Account> findAccountsByBlockedTillIsNotNullAndBlockedTillIsBefore(LocalDateTime now);
}
