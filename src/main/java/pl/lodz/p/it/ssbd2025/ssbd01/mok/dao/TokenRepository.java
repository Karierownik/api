package pl.lodz.p.it.ssbd2025.ssbd01.mok.dao;

import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY)
public interface TokenRepository extends Repository<Token, UUID> {

    List<Token> findAllByAccount_Id(UUID accountId);

    Optional<Token> findByIdAndTokenType(UUID id, TokenType tokenType);

    Optional<Token> findByAccount_IdAndTokenType(UUID accountId, TokenType tokenType);

    void delete(Token token);

    void deleteAllInBatch();

    Token saveAndFlush(Token token);

    Token save(Token token);

    void deleteById(UUID id);

    Optional<Token> findById(UUID tokenId);

    void deleteAll(Iterable<Token> tokens);

    Optional<Token> getTokenByAccountAndTokenType(Account account, TokenType type);
}
