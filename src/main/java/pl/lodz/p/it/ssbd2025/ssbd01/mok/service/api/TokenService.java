package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;

import java.util.List;
import java.util.UUID;

@Service
public interface TokenService {

    @PreAuthorize("isAnonymous()")
    void createPasswordResetToken(Account account);

    @PreAuthorize("isAnonymous()")
    void createTwoFactorAuthToken(Account account, String authCode);

    @PreAuthorize("isAnonymous()")
    void createOneTimePasswordToken(Account account, String password);

    @PreAuthorize("isAuthenticated()")
    void createChangeEmailToken(Account account, String newEmail);

    @PreAuthorize("permitAll()")
    void createRevokeEmailChangeToken(Account account, String newEmail);

    @PreAuthorize("isAnonymous()")
    void createActivationToken(Account account);

    @PreAuthorize("permitAll()")
    Token getValidTokenOfType(UUID id, TokenType type);

    @PreAuthorize("permitAll()")
    void delete(Token token);

    @PreAuthorize("hasAnyRole('SYSTEM')")
    List<Token> findAllByAccountId(UUID accountId);

    @PreAuthorize("hasAnyRole('SYSTEM')")
    void deleteAll(List<Token> tokens);

    @PreAuthorize("isAnonymous()")
    void deleteTokenOfType(Account account, TokenType tokenType);

    @PreAuthorize("isAnonymous()")
    void createUnblockAfterInactivityToken(Account account);

    @PreAuthorize("isAnonymous()")
    Token findValidTokenByAccountIdAndTokenType(UUID accountId, TokenType type);

    @PreAuthorize("permitAll()")
    void deleteById(UUID tokenId);
}
