package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.LoginAttempt;

import java.util.List;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "mokTransactionManager")
public interface MOKLoginAttemptRepository extends JpaRepository<LoginAttempt, UUID> {
    List<LoginAttempt> findLoginAttemptsByAccount_LoginOrderByTimeDesc(String login);

    List<LoginAttempt> findLoginAttemptsByAccount_Login(String login);

    int countAllByAccount_Login(String login);
}
