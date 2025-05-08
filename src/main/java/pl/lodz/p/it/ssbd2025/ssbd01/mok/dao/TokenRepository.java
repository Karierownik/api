package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TokenRepository extends JpaRepository<Token, UUID> {

    List<Token> findAllByAccount_Id(UUID accountId);

    Optional<Token> findByIdAndTokenType(UUID id, TokenType tokenType);

    Optional<Token> findByAccount_IdAndTokenType(UUID accountId, TokenType tokenType);

}
