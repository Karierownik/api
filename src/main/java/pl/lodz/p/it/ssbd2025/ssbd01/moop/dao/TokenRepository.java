package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;

import java.util.UUID;

public interface TokenRepository extends JpaRepository<Token, UUID> {

}
