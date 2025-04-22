package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.implementations;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LoginDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.RefreshTokenNotFound;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api.AuthenticationController;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AuthenticationService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "mokTransactionManager")
public class AuthenticationControllerImpl implements AuthenticationController {

    private final AuthenticationService authenticationService;
    private final AuthProvider authProvider;
    private final AccountService accountService;


    @Override
    public ResponseEntity<Void> login(LoginDTO loginDTO, HttpServletResponse response) {
        Account account = authenticationService.login(loginDTO.getLogin(), loginDTO.getPassword());
        ResponseCookie authCookie = authProvider.createAuthCookie(account);
        ResponseCookie refreshCookie = authProvider.createRefreshCookie(account);
        response.addHeader(HttpHeaders.SET_COOKIE, authCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> logout(String authToken, String refreshToken, HttpServletResponse response) {
        if (authToken == null && refreshToken == null) {
            return ResponseEntity.ok().build();
        }
        String login = authProvider.extractLogin(authToken != null ? authToken : refreshToken);
        Account account = accountService.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(account);
        ResponseCookie refreshCookie = authProvider.createRefreshCookie(account);
        response.addHeader(HttpHeaders.SET_COOKIE, authProvider.expireCookie(authCookie).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, authProvider.expireCookie(refreshCookie).toString());
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> refresh(String refreshToken, HttpServletResponse response) {
        if (refreshToken == null) {
            throw new RefreshTokenNotFound();
        }
        String login = authProvider.extractLogin(refreshToken);
        Account account = accountService.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(account);
        ResponseCookie refreshCookie = authProvider.createRefreshCookie(account);
        response.addHeader(HttpHeaders.SET_COOKIE, authCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        return ResponseEntity.ok().build();
    }
}
