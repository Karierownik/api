package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;

import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "mokTransactionManager")
public interface MOKLocationRepository extends JpaRepository<Location, UUID> {
    Optional<Location> findByName(String name);
}
