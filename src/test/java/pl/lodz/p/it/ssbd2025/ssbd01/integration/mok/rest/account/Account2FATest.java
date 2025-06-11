package pl.lodz.p.it.ssbd2025.ssbd01.integration.mok.rest.account;


import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Cookies;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LoginDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.TwoFactorCodeDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.AuthConsts;

import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.*;

@ExtendWith(MockitoExtension.class)
class Account2FATest extends AccountIntegrationTestBase{

    private static Stream<Arguments> invalidArguments() {
        return Stream.of(
                Arguments.of("        ", TWO_FACTOR_CODE_BLANK),
                Arguments.of("1", TWO_FACTOR_CODE_TOO_SHORT),
                Arguments.of("1111111111111111111111", TWO_FACTOR_CODE_TOO_LONG)
        );
    }

    @Test
    void shouldSendMail_LoginWithout2FA() {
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
    void shouldSendMail_LoginWith2FA() {
        Account account = testService.create2FAAccount();

        LoginDTO loginDTO = new LoginDTO(account.getLogin(), "P@ssw0rd!");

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
                eq(account.getEmail()),
                eq(Locale.of(account.getLanguage())),
                any()
        );
    }

    @Test
    void shouldAuthenticate2FA() {
        Account account = testService.create2FAAccount();
        String twoFactorCode = authProvider.getRandomNumber(8);
        Cookie twoFactorCookie = testService.create2FACookie(account, 5, twoFactorCode);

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

    @ParameterizedTest
    @MethodSource("invalidArguments")
    void shouldNotAuthenticate2FA_validationErrors(String code, String expectedMessage) {
        Account account = testService.create2FAAccount();
        Cookie twoFactorCookie = testService.create2FACookie(account, 5, authProvider.getRandomNumber(8));

        TwoFactorCodeDTO twoFactorCodeDTO = new TwoFactorCodeDTO(code);

        RestAssured.given()
                .cookie(twoFactorCookie.getName(), twoFactorCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "pl")
                .body(twoFactorCodeDTO)
                .post( "api/auth/two-factor" )
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("invalidParams.reason[0]", org.hamcrest.Matchers.containsString(expectedMessage));
    }

    @Test
    void shouldNotAuthenticate2FA_invalidCode() {
        Account account = testService.create2FAAccount();
        Cookie twoFactorCookie = testService.create2FACookie(account, 5, authProvider.getRandomNumber(8));

        TwoFactorCodeDTO twoFactorCodeDTO = new TwoFactorCodeDTO("wrongggg");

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
    void shouldNotAuthenticate2FA_expiredToken(){
        Account account = testService.create2FAAccount();
        String twoFactorCode = authProvider.getRandomNumber(8);
        Cookie twoFactorCookie = testService.create2FACookie(account, -5, twoFactorCode);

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
