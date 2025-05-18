package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.AccountAttribute;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.AccountAttributeId;

import java.util.List;
import java.util.Optional;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "mokTransactionManager")
public interface MOKAccountAttributeRepository extends Repository<AccountAttribute, AccountAttributeId> {

    List<AccountAttribute> findByAccount_Login(String login);

    Optional<AccountAttribute> findById(AccountAttributeId id);

    AccountAttribute saveAndFlush(AccountAttribute accountAttribute);

    void deleteAllInBatch();


}