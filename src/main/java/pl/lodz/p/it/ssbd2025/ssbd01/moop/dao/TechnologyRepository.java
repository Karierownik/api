package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface TechnologyRepository extends Repository<Technology, UUID>, JpaSpecificationExecutor<Technology>, TechnologyRepositoryCustom {
    Optional<Technology> findByName(String name);

    Optional<Technology> findById(UUID technologyUuid);

    @Query("""
            SELECT new pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO(t.id,t.name,t.description,t.version)
                FROM Technology t WHERE t.id = :id""")
    Optional<TechnologyOutputForUpdateDTO> findByIdProjection(UUID id);

    List<Technology> findAll();

    Technology saveAndFlush(Technology technology);

    <S extends Technology> List<S> saveAllAndFlush(Iterable<S> entities);

    void delete(Technology technology);

    void deleteAllInBatch();

    void deleteById(UUID id);

    Optional<Technology> findByNameIgnoreCase(String name);
}
