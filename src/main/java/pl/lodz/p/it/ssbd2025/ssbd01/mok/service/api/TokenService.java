package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;

import java.util.List;
import java.util.UUID;

@Service
public interface TokenService {

    void createPasswordResetToken(Account account);

    void createTwoFactorAuthToken(Account account, String authCode);

    void createOneTimePasswordToken(Account account, String password);

    void createChangeEmailToken(Account account, String newEmail);

    void createRevokeEmailChangeToken(Account account, String newEmail);

    void createActivationToken(Account account);

    Token getValidTokenOfType(UUID id, TokenType type);

    void delete(Token token);

    List<Token> findAllByAccountId(UUID accountId);

    void deleteAll(List<Token> tokens);

    void deleteTokenOfType(Account account, TokenType tokenType);

    void createUnblockAfterInactivityToken(Account account);

    @Transactional(propagation = Propagation.REQUIRED, readOnly = true, transactionManager = "mokTransactionManager")
    Token findValidTokenByAccountIdAndTokenType(UUID accountId, TokenType type);
}
