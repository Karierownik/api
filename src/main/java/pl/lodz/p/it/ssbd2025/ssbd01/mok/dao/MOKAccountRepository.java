package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY)
public interface MOKAccountRepository extends Repository<Account, UUID> {
    Optional<Account> findByLogin(String login);

    Optional<Account> findByEmail(String email);

    List<Account> findAllByEmailContains(String email);

    List<Account> findAllByRoles_RoleName(RoleName roleName);

    List<Account> findByEmailContainsAndRoles_RoleName(String email, RoleName roleName);

    List<Account> findAllByVerified(boolean verified);

    List<Account> findAllByVerifiedAndCreatedAtBefore(boolean verified, LocalDateTime createdAt);

    List<Account> findAccountsByBlockedTillIsNotNullAndBlockedTillIsBefore(LocalDateTime now);

    Account saveAndFlush(Account account);

    List<Account> findAll();

    Optional<Account> findById(UUID id);

    @Query("""
        SELECT a FROM Account a
        JOIN LoginAttempt la ON a.id=la.account.id
        WHERE la.success=true AND la.time < :date""")
    List<Account> findAllByLastSucessfulLoginIsBefore(LocalDateTime date);

    void save(Account account);

    void delete(Account account);

    void deleteAllInBatch();
}
