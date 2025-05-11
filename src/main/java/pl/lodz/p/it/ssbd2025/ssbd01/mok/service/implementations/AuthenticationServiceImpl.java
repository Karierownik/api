package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.TokenNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.TokenRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AuthenticationService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final MOKAccountRepository accountRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Account login(String login, String password) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(login, password)
            );
        } catch (LockedException e) {
            throw new BlockedAccountException();
        } catch (DisabledException e) {
            throw new NotVerifiedAccountException();
        } catch (AccountNotFoundException | BadCredentialsException e) {
            throw new InvalidEmailOrPasswordException();
        }
        return accountRepository.findByLogin(login).orElseThrow(AccountNotFoundException::new);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "mokTransactionManager")
    @Override
    public Account verifyTwoFactorAuth(String authCode, String username) {
        if (authCode == null || authCode.isBlank()) {
            throw new Invalid2faCodeException();
        }
        Account account = accountRepository.findByLogin(username).orElseThrow(AccountNotFoundException::new);
        Token token = tokenRepository.findByAccount_IdAndTokenType(account.getId(), TokenType.TWO_FACTOR_AUTH)
                .orElseThrow(TokenNotFoundException::new);
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenExpiredException();
        }
        if (!passwordEncoder.matches(authCode, token.getContent())) {
            throw new Invalid2faCodeException();
        }
        tokenRepository.delete(token); // token is used, so we delete it
        return account;
    }


}
