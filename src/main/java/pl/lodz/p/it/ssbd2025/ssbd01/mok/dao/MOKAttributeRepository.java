package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Attribute;

import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "mokTransactionManager")
public interface MOKAttributeRepository extends Repository<Attribute, UUID> {

    Optional<Attribute> findByName(String name);

    void deleteAllInBatch();
}