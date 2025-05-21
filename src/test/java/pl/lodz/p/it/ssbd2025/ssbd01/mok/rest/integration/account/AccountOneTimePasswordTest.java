package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Cookies;
import jakarta.servlet.http.Cookie;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LoginWithEmailRequestDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.OneTimeCodeDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.TokenService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.AuthConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.time.LocalDateTime;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AccountOneTimePasswordTest extends AccountIntegrationTestBase {

    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    private TokenService tokenService;

    @Test
    void shouldSendMail_OneTimePasswordRequest() {
        LoginWithEmailRequestDTO loginWithEmailRequestDTO = new LoginWithEmailRequestDTO(moderator.getEmail());

        Cookies cookies = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(loginWithEmailRequestDTO)
                .header("Accept-Language", "pl")
                .post("api/auth/code-login/request")
                .then()
                .statusCode(HttpStatus.ACCEPTED.value())
                .extract().detailedCookies();

        assertTrue(cookies.hasCookieWithName(AuthConsts.ONE_TIME_PASSWORD_AUTH_COOKIE_NAME));
        assertFalse(cookies.hasCookieWithName(AuthConsts.AUTH_COOKIE_NAME));

        verify(mailService, times(1)).sendOneTimePasswordMail(
                eq(moderator.getEmail()),
                eq(Locale.of(moderator.getLanguage())),
                any()
        );
    }

    @Test
    void shouldNotSendMail_OneTimePasswordRequest_AccountNotFound() {
        LoginWithEmailRequestDTO loginWithEmailRequestDTO = new LoginWithEmailRequestDTO("nonExisting@email.pl");

        Cookies cookies = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(loginWithEmailRequestDTO)
                .header("Accept-Language", "pl")
                .post("api/auth/code-login/request")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .extract().detailedCookies();

        assertFalse(cookies.hasCookieWithName(AuthConsts.ONE_TIME_PASSWORD_AUTH_COOKIE_NAME));
        assertFalse(cookies.hasCookieWithName(AuthConsts.AUTH_COOKIE_NAME));

        verify(mailService, times(0)).sendOneTimePasswordMail(
                eq("nonExisting@email.pl"),
                eq(Locale.of("pl")),
                any()
        );
    }

    @Test
    void shouldNotSendMail_OneTimePasswordRequest_EmailNotValid() {
        LoginWithEmailRequestDTO loginWithEmailRequestDTO = new LoginWithEmailRequestDTO("notvalid");

        Cookies cookies = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(loginWithEmailRequestDTO)
                .header("Accept-Language", "pl")
                .post("api/auth/code-login/request")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem("account.email.invalid.format"))
                .extract().detailedCookies();

        assertFalse(cookies.hasCookieWithName(AuthConsts.ONE_TIME_PASSWORD_AUTH_COOKIE_NAME));
        assertFalse(cookies.hasCookieWithName(AuthConsts.AUTH_COOKIE_NAME));

        verify(mailService, times(0)).sendOneTimePasswordMail(
                eq("notvalid"),
                eq(Locale.of("pl")),
                any()
        );
    }

    @Test
    void shouldAuthenticateOneTimePassword() {
        Cookie oneTimePasswordCookie = authProvider.createOneTimePasswordAuthCookie(moderator);
        String oneTimePassword = authProvider.generateOneTimePassword(10);
        Token token = new Token(TokenType.ONE_TIME_PASSWORD, moderator, LocalDateTime.now().plusMinutes(ApplicationConsts.ONE_TIME_PASSWORD_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(oneTimePassword));
        testService.saveAndFlush(token);

        OneTimeCodeDTO oneTimeCodeDTO = new OneTimeCodeDTO(oneTimePassword);

        Cookies cookies = RestAssured.given()
                .cookie(oneTimePasswordCookie.getName(), oneTimePasswordCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(oneTimeCodeDTO)
                .post("api/auth/code-login/verify")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract().detailedCookies();

        assertTrue(cookies.hasCookieWithName(AuthConsts.ONE_TIME_PASSWORD_AUTH_COOKIE_NAME));
        assertEquals(0, cookies.get(AuthConsts.ONE_TIME_PASSWORD_AUTH_COOKIE_NAME).getMaxAge());
        assertTrue(cookies.hasCookieWithName(AuthConsts.AUTH_COOKIE_NAME));
    }

    @Test
    void shouldNotAuthenticateOneTimePassword_invalidCode() {
        Cookie oneTimePasswordCookie = authProvider.createOneTimePasswordAuthCookie(moderator);
        String oneTimePassword = authProvider.generateOneTimePassword(10);

        Token token = new Token(TokenType.ONE_TIME_PASSWORD, moderator, LocalDateTime.now().plusMinutes(ApplicationConsts.ONE_TIME_PASSWORD_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(oneTimePassword));
        testService.saveAndFlush(token);

        OneTimeCodeDTO oneTimeCodeDTO = new OneTimeCodeDTO("wrongcode0");

        RestAssured.given()
                .cookie(oneTimePasswordCookie.getName(), oneTimePasswordCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(oneTimeCodeDTO)
                .post("api/auth/code-login/verify")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldNotAuthenticate2FA_codeBlank() {
        Cookie oneTimePasswordCookie = authProvider.createOneTimePasswordAuthCookie(moderator);
        String oneTimePassword = authProvider.generateOneTimePassword(10);

        Token token = new Token(TokenType.ONE_TIME_PASSWORD, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.ONE_TIME_PASSWORD_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(oneTimePassword));
        testService.saveAndFlush(token);

        RestAssured.given()
                .cookie(oneTimePasswordCookie.getName(), oneTimePasswordCookie.getValue())
                .contentType(ContentType.JSON)
                .body("{}")
                .header("Accept-Language", "pl")
                .post("api/auth/code-login/verify")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ONE_TIME_CODE_BLANK));
    }

    @Test
    void shouldNotAuthenticate2FA_codeTooShort() {
        Cookie oneTimePasswordCookie = authProvider.createOneTimePasswordAuthCookie(moderator);

        OneTimeCodeDTO oneTimeCodeDTO = new OneTimeCodeDTO("1");

        RestAssured.given()
                .cookie(oneTimePasswordCookie.getName(), oneTimePasswordCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(oneTimeCodeDTO)
                .post("api/auth/code-login/verify")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ONE_TIME_CODE_TOO_SHORT));
    }

    @Test
    void shouldNotAuthenticate2FA_codeTooLong() {
        Cookie oneTimePasswordCookie = authProvider.createOneTimePasswordAuthCookie(moderator);
        String oneTimePassword = authProvider.generateOneTimePassword(10);

        Token token = new Token(TokenType.ONE_TIME_PASSWORD, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.ONE_TIME_PASSWORD_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(oneTimePassword));
        testService.saveAndFlush(token);

        OneTimeCodeDTO oneTimeCodeDTO = new OneTimeCodeDTO("bsdfysyfhjwrrh897732");

        RestAssured.given()
                .cookie(oneTimePasswordCookie.getName(), oneTimePasswordCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(oneTimeCodeDTO)
                .post("api/auth/code-login/verify")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ONE_TIME_CODE_TOO_LONG));
    }

    @Test
    void shouldNotAuthenticate2FA_expiredToken() {
        Cookie oneTimePasswordCookie = authProvider.createOneTimePasswordAuthCookie(moderator);
        String oneTimePassword = authProvider.generateOneTimePassword(10);

        Token token = new Token(TokenType.ONE_TIME_PASSWORD, moderator, LocalDateTime.now().minusMinutes(1));
        token.setContent(passwordEncoder.encode(oneTimePassword));
        testService.saveAndFlush(token);

        OneTimeCodeDTO oneTimeCodeDTO = new OneTimeCodeDTO(oneTimePassword);

        RestAssured.given()
                .cookie(oneTimePasswordCookie.getName(), oneTimePasswordCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(oneTimeCodeDTO)
                .post("api/auth/code-login/verify")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }
}
