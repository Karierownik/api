package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.domain.Limit;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.LoginAttempt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "mokTransactionManager")
public interface MOKLoginAttemptRepository extends Repository<LoginAttempt, UUID> {
    List<LoginAttempt> findLoginAttemptsByAccount_LoginOrderByTimeDesc(String login, Limit limit);

    List<LoginAttempt> getLoginAttemptByAccount_Id(UUID id, Limit limit);

    List<LoginAttempt> findLoginAttemptsByAccount_LoginAndTimeAfterOrderByTimeDesc(String login, LocalDateTime lastBlocked, Limit of);

    void saveAndFlush(LoginAttempt loginAttempt);

    void deleteAllInBatch();
}
