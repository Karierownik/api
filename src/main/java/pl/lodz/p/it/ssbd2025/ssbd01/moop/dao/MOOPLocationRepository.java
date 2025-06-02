package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface MOOPLocationRepository extends Repository<Location, UUID> {
    Optional<Location> findByName(String name);

    Optional<Location> findById(UUID locationUuid);

    List<Location> findAll();

    Location save(Location location);

    Location saveAndFlush(Location location);

    void deleteAllInBatch();

    <S extends Location> List<S> saveAllAndFlush(Iterable<S> entities);
}
