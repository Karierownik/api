package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.repository.Repository;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends Repository<Role, UUID> {
    Optional<Role> findByRoleName(RoleName role);

    Role saveAndFlush(Role role);
}
