package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

import java.util.Optional;
import java.util.UUID;

public interface ProfileTechnologyRepository extends JpaRepository<Technology, UUID> {
    Optional<Technology> findByName(String name);
}
