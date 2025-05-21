package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;

import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface MOOPLocationRepository extends Repository<Location, UUID> {
    Optional<Location> findByName(String name);

    Optional<Location> findById(UUID locationUuid);

    Location save(Location location);

    Location saveAndFlush(Location location);
}
