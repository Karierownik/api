package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.util.Optional;
import java.util.UUID;

public interface ProfileAccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByLogin(String login);
}
