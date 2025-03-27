package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.Optional;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByRoleName(RoleName role);
}
