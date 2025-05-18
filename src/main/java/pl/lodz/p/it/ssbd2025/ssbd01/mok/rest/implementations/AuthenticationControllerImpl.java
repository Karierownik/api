package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.implementations;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.MessageOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.LoginTokenNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.TokenInvalidException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.RefreshTokenNotFound;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api.AuthenticationController;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AuthenticationService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.TokenService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

import java.util.Locale;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "mokTransactionManager")
@MethodCallLogged
public class AuthenticationControllerImpl implements AuthenticationController {

    private final AuthenticationService authenticationService;
    private final AuthProvider authProvider;
    private final AccountService accountService;
    private final MailService mailService;
    private final TokenService tokenService;


    @Override
    public ResponseEntity<MessageOutputDTO> login(String language, LoginDTO loginDTO, HttpServletRequest request,
                                                  HttpServletResponse response) {
        Account accountByLogin = authenticationService.login(loginDTO.login(), loginDTO.password());

        if (accountByLogin.isTwoFactorEnabled()) {
            Cookie twoFactorCookie = authProvider.createTwoFactorAuthCookie(accountByLogin);
            response.addCookie(twoFactorCookie);
            tokenService.createTwoFactorAuthToken(accountByLogin, authProvider.getRandomNumber(8));
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(new MessageOutputDTO(I18n.TWO_FACTOR_ENABLED));
        }

        if (accountByLogin.isPasswordChangeRequired()) {
            Cookie passwordChangeCookie = authProvider.createPasswordChangeCookie(accountByLogin);
            response.addCookie(passwordChangeCookie);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(new MessageOutputDTO(I18n.PASSWORD_CHANGE_REQUIRED));
        }


        Account account = accountService.updateLang(language, accountByLogin);

        if (account.getRoles().stream().anyMatch(
                role -> role.getRoleName()== RoleName.ADMIN)) {
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isBlank()) {
                ip = request.getRemoteAddr();
            } else {
                ip = ip.split(",")[0];
            }
            mailService.sendAdministratorLoginMail(account.getEmail(), Locale.forLanguageTag(account.getLanguage()), ip);
        }
        Cookie authCookie = authProvider.createAuthCookie(account);
        Cookie refreshCookie = authProvider.createRefreshCookie(account);
        response.addCookie(authCookie);
        response.addCookie(refreshCookie);
        return ResponseEntity.ok(new MessageOutputDTO(I18n.LOGIN_SUCCESS));
    }

    @Override
    public ResponseEntity<Void> logout(String authToken, String refreshToken, HttpServletResponse response) {
        if (authToken == null && refreshToken == null) {
            return ResponseEntity.ok().build();
        }
        String login = authProvider.extractLogin(authToken != null ? authToken : refreshToken);
        Account account = accountService.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        Cookie authCookie = authProvider.createAuthCookie(account);
        Cookie refreshCookie = authProvider.createRefreshCookie(account);
        response.addCookie(authProvider.expireCookie(authCookie));
        response.addCookie(authProvider.expireCookie(refreshCookie));
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> refresh(String refreshToken, HttpServletResponse response) {
        if (refreshToken == null) {
            throw new RefreshTokenNotFound();
        }
        String login = authProvider.extractLogin(refreshToken);
        Account account = accountService.findByLogin(login).orElseThrow(AccountNotFoundException::new);
        Cookie authCookie = authProvider.createAuthCookie(account);
        response.addCookie(authCookie);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<MessageOutputDTO> authenticateTwoFactor(String language, String loginCookie, TwoFactorCodeDTO twoFactorCode, HttpServletResponse response) {
        if (loginCookie==null) {
            throw new LoginTokenNotFoundException();
        }

        if (!authProvider.validateToken(loginCookie)) throw new TokenInvalidException();
        String login = authProvider.extractLogin(loginCookie);

        Account accountByLogin = authenticationService.verifyTwoFactorAuth(twoFactorCode.code(), login);
        Account account = accountService.updateLang(language, accountByLogin);

        if (accountByLogin.isPasswordChangeRequired()) {
            Cookie passwordChangeCookie = authProvider.createPasswordChangeCookie(accountByLogin);
            response.addCookie(passwordChangeCookie);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(new MessageOutputDTO(I18n.PASSWORD_CHANGE_REQUIRED));
        }

        Cookie authCookie = authProvider.createAuthCookie(account);
        Cookie refreshCookie = authProvider.createRefreshCookie(account);
        Cookie twoFactorAuthCookie = authProvider.expireCookie(authProvider.createTwoFactorAuthCookie(account));
        response.addCookie(authCookie);
        response.addCookie(refreshCookie);
        response.addCookie(twoFactorAuthCookie);
        return ResponseEntity.ok(new MessageOutputDTO(I18n.LOGIN_SUCCESS));
    }

    @Override
    public ResponseEntity<Void> authenticateUsingOneTimeCode(String language, String loginCookie, OneTimeCodeDTO oneTimeCode, HttpServletResponse response) {
        if (loginCookie == null) {
            throw new LoginTokenNotFoundException();
        }

        if (!authProvider.validateToken(loginCookie)) throw new TokenInvalidException();
        String login = authProvider.extractLogin(loginCookie);

        Account accountByLogin = authenticationService.verifyOneTimeCode(oneTimeCode.code(), login);
        Account account = accountService.updateLang(language, accountByLogin);

        Cookie authCookie = authProvider.createAuthCookieOneTimeCode(account);
        Cookie oneTimePasswordCookie = authProvider.expireCookie(authProvider.createOneTimePasswordAuthCookie(account));
        response.addCookie(authCookie);
        response.addCookie(oneTimePasswordCookie);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> changePassword(String passwordChangeCookie, AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO, HttpServletResponse response) {
        if (passwordChangeCookie == null) {
            throw new LoginTokenNotFoundException();
        }

        if (!authProvider.validateToken(passwordChangeCookie)) throw new TokenInvalidException();
        String login = authProvider.extractLogin(passwordChangeCookie);
        accountService.changePassword(login, accountChangePasswordByAdminDTO.password());
        Account account = accountService.findByLogin(login).orElseThrow(AccountNotFoundException::new);

        Cookie authCookie = authProvider.createAuthCookie(account);
        Cookie refreshCookie = authProvider.createRefreshCookie(account);
        Cookie twoFactorAuthCookie = authProvider.expireCookie(authProvider.createPasswordChangeCookie(account));
        response.addCookie(authCookie);
        response.addCookie(refreshCookie);
        response.addCookie(twoFactorAuthCookie);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> requestOneTimeCode(String language, LoginWithEmailRequestDTO loginWithEmailRequestDTO, HttpServletResponse response) {
        authenticationService.sendOneTimeCode(loginWithEmailRequestDTO.email(), Locale.forLanguageTag(language));
        Account accountByEmail = accountService.findByEmail(loginWithEmailRequestDTO.email()).orElseThrow(AccountNotFoundException::new);
        Cookie oneTimePasswordCookie = authProvider.createOneTimePasswordAuthCookie(accountByEmail);
        response.addCookie(oneTimePasswordCookie);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}
