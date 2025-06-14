package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface SpecialisationRepository extends Repository<Specialisation, UUID>, JpaSpecificationExecutor<Specialisation> {
    Optional<Specialisation> findByName(String name);

    Optional<Specialisation> findById(UUID specialisationId);

    Specialisation saveAndFlush(Specialisation specialisation);

    Optional<Specialisation> findByNameIgnoreCase(String name);

    Optional<Specialisation>  findFirstByOrderByIdAsc();

    void delete(Specialisation specialisation);

    List<Specialisation> findAll();

    <S extends Specialisation> List<S> saveAllAndFlush(Iterable<S> entities);

    void deleteAllInBatch();

    List<Specialisation> findByNameContainingIgnoreCase(String filter);

    void deleteById(UUID id);
}
