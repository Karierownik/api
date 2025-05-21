package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;


import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Cookies;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LoginDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.TwoFactorCodeDTO;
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
class Account2FATest extends AccountIntegrationTestBase{

    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    private TokenService tokenService;

    @Test
    void shouldSendMail_LoginWith2FA() {
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        admin.setTwoFactorEnabled(true);
        testService.saveAndFlush(admin);

        LoginDTO loginDTO = new LoginDTO(admin.getLogin(), "P@ssw0rd!");

        Cookies cookies = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(loginDTO)
                .header("Accept-Language", "pl")
                .post( "api/auth/login" )
                .then()
                .statusCode(HttpStatus.ACCEPTED.value())
                .extract().detailedCookies();

        assertTrue(cookies.hasCookieWithName(AuthConsts.TWO_FACTOR_AUTH_COOKIE_NAME));
        assertFalse(cookies.hasCookieWithName(AuthConsts.AUTH_COOKIE_NAME));
        assertFalse(cookies.hasCookieWithName(AuthConsts.REFRESH_COOKIE_NAME));


        verify(mailService, times(1)).send2FAuthenticationCodeMail(
                eq(admin.getEmail()),
                eq(Locale.of(admin.getLanguage())),
                any()
        );
    }

    @Test
    void shouldSendMail_LoginWithout2FA() {
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        testService.saveAndFlush(admin);

        LoginDTO loginDTO = new LoginDTO(admin.getLogin(), "P@ssw0rd!");

        Cookies cookies = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(loginDTO)
                .header("Accept-Language", "pl")
                .post( "api/auth/login" )
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract().detailedCookies();

        assertFalse(cookies.hasCookieWithName(AuthConsts.TWO_FACTOR_AUTH_COOKIE_NAME));
        assertTrue(cookies.hasCookieWithName(AuthConsts.AUTH_COOKIE_NAME));
        assertTrue(cookies.hasCookieWithName(AuthConsts.REFRESH_COOKIE_NAME));

        verify(mailService, times(0)).send2FAuthenticationCodeMail(
                eq(admin.getEmail()),
                eq(Locale.of(admin.getLanguage())),
                any()
        );
    }

    @Test
    void shouldAuthenticate2FA() {
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        admin.setTwoFactorEnabled(true);
        testService.saveAndFlush(admin);

        Cookie twoFactorCookie = authProvider.createTwoFactorAuthCookie(admin);
        String twoFactorCode = authProvider.getRandomNumber(8);

        Token token = new Token(TokenType.TWO_FACTOR_AUTH, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.TWO_FACTOR_AUTH_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(twoFactorCode));
        testService.saveAndFlush(token);

        TwoFactorCodeDTO twoFactorCodeDTO = new TwoFactorCodeDTO(twoFactorCode);

        Cookies cookies = RestAssured.given()
                .cookie(twoFactorCookie.getName(), twoFactorCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(twoFactorCodeDTO)
                .post( "api/auth/two-factor" )
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract().detailedCookies();

        assertTrue(cookies.hasCookieWithName(AuthConsts.TWO_FACTOR_AUTH_COOKIE_NAME));
        assertEquals(0, cookies.get(AuthConsts.TWO_FACTOR_AUTH_COOKIE_NAME).getMaxAge());
        assertTrue(cookies.hasCookieWithName(AuthConsts.AUTH_COOKIE_NAME));
        assertTrue(cookies.hasCookieWithName(AuthConsts.REFRESH_COOKIE_NAME));
    }

    @Test
    void shouldNotAuthenticate2FA_invalidCode() {
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        admin.setTwoFactorEnabled(true);
        testService.saveAndFlush(admin);

        Cookie twoFactorCookie = authProvider.createTwoFactorAuthCookie(admin);
        String twoFactorCode = authProvider.getRandomNumber(8);

        Token token = new Token(TokenType.TWO_FACTOR_AUTH, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.TWO_FACTOR_AUTH_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(twoFactorCode));
        testService.saveAndFlush(token);

        TwoFactorCodeDTO twoFactorCodeDTO = new TwoFactorCodeDTO("wrong code");

        RestAssured.given()
                .cookie(twoFactorCookie.getName(), twoFactorCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(twoFactorCodeDTO)
                .post( "api/auth/two-factor" )
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotAuthenticate2FA_codeBlank() {
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        admin.setTwoFactorEnabled(true);
        testService.saveAndFlush(admin);

        Cookie twoFactorCookie = authProvider.createTwoFactorAuthCookie(admin);
        String twoFactorCode = authProvider.getRandomNumber(8);

        Token token = new Token(TokenType.TWO_FACTOR_AUTH, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.TWO_FACTOR_AUTH_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(twoFactorCode));
        testService.saveAndFlush(token);

        RestAssured.given()
                .cookie(twoFactorCookie.getName(), twoFactorCookie.getValue())
                .contentType(ContentType.JSON)
                .body("{}")
                .header("Accept-Language", "pl")
                .post( "api/auth/two-factor" )
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message[0]", org.hamcrest.Matchers.containsString(ValidationConsts.TWO_FACTOR_CODE_BLANK));
    }

    @Test
    void shouldNotAuthenticate2FA_codeTooShort() {
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        admin.setTwoFactorEnabled(true);
        testService.saveAndFlush(admin);

        Cookie twoFactorCookie = authProvider.createTwoFactorAuthCookie(admin);
        String twoFactorCode = authProvider.getRandomNumber(8);

        Token token = new Token(TokenType.TWO_FACTOR_AUTH, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.TWO_FACTOR_AUTH_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(twoFactorCode));
        testService.saveAndFlush(token);

        TwoFactorCodeDTO twoFactorCodeDTO = new TwoFactorCodeDTO("1");

        RestAssured.given()
                .cookie(twoFactorCookie.getName(), twoFactorCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(twoFactorCodeDTO)
                .post( "api/auth/two-factor" )
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message[0]", org.hamcrest.Matchers.containsString(ValidationConsts.TWO_FACTOR_CODE_TOO_SHORT));
    }

    @Test
    void shouldNotAuthenticate2FA_codeTooLong() {
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        admin.setTwoFactorEnabled(true);
        testService.saveAndFlush(admin);

        Cookie twoFactorCookie = authProvider.createTwoFactorAuthCookie(admin);
        String twoFactorCode = authProvider.getRandomNumber(8);

        Token token = new Token(TokenType.TWO_FACTOR_AUTH, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.TWO_FACTOR_AUTH_TOKEN_EXPIRATION_MINUTES));
        token.setContent(passwordEncoder.encode(twoFactorCode));
        testService.saveAndFlush(token);

        TwoFactorCodeDTO twoFactorCodeDTO = new TwoFactorCodeDTO("1111111111");

        RestAssured.given()
                .cookie(twoFactorCookie.getName(), twoFactorCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(twoFactorCodeDTO)
                .post( "api/auth/two-factor" )
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message[0]", org.hamcrest.Matchers.containsString(ValidationConsts.TWO_FACTOR_CODE_TOO_LONG));
    }

    @Test
    void shouldNotAuthenticate2FA_expiredToken(){
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        admin.setTwoFactorEnabled(true);
        testService.saveAndFlush(admin);

        Cookie twoFactorCookie = authProvider.createTwoFactorAuthCookie(admin);
        String twoFactorCode = authProvider.getRandomNumber(8);
        Token token = new Token(TokenType.TWO_FACTOR_AUTH, admin,LocalDateTime.now().minusMinutes(1));
        token.setContent(passwordEncoder.encode(twoFactorCode));
        testService.saveAndFlush(token);


        TwoFactorCodeDTO twoFactorCodeDTO = new TwoFactorCodeDTO(twoFactorCode);

        RestAssured.given()
                .cookie(twoFactorCookie.getName(), twoFactorCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(twoFactorCodeDTO)
                .post( "api/auth/two-factor" )
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }



}
