package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface DomainRepository extends Repository<Domain, UUID>, JpaSpecificationExecutor<Domain> {

    Optional<Domain> findByName(String name);

    Optional<Domain> findById(UUID id);

    <S extends Domain> List<S> saveAllAndFlush(Iterable<S> entities);

    void deleteAllInBatch();

    List<Domain> findAll();

    List<Domain> findByNameContainingIgnoreCase(String name);
}
