package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.LoginAttempt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "mokTransactionManager")
public interface MOKLoginAttemptRepository extends JpaRepository<LoginAttempt, UUID> {
    List<LoginAttempt> findLoginAttemptsByAccount_LoginOrderByTimeDesc(String login, Limit limit);

    List<LoginAttempt> findLoginAttemptsByAccount_Login(String login);

    int countAllByAccount_Login(String login);

    List<LoginAttempt> getLoginAttemptByAccount_Id(UUID id, Limit limit);

    long countAllBySuccessAndAccount_Login(boolean b, String login);

    List<LoginAttempt> findLoginAttemptsByAccount_LoginAndTimeAfterOrderByTimeDesc(String login, LocalDateTime lastBlocked, Limit of);
}
