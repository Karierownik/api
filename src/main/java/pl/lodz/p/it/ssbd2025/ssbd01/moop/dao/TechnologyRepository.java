package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface TechnologyRepository extends Repository<Technology, UUID>, JpaSpecificationExecutor<Technology> {
    Optional<Technology> findByName(String name);

    Optional<Technology> findById(UUID technologyUuid);

    List<Technology> findAll();

    List<Technology> findByNameContainingIgnoreCase(String name);

    Optional<Technology> findByNameIgnoreCase(String name);

    Technology saveAndFlush(Technology technology);

    <S extends Technology> List<S> saveAllAndFlush(Iterable<S> entities);

    void delete(Technology technology);

    void deleteAllInBatch();

    void deleteById(UUID id);
}
