package pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.LoginAttempt;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKLoginAttemptRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AuthenticationService;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "mokTransactionManager")
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final MOKAccountRepository accountRepository;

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


}
