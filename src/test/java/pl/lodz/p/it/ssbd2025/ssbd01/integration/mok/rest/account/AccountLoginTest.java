package pl.lodz.p.it.ssbd2025.ssbd01.integration.mok.rest.account;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LoginDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.AuthConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

import static org.junit.jupiter.api.Assertions.*;

class AccountLoginTest extends AccountIntegrationTestBase {

    @Autowired
    private AuthProvider authProvider;

    @Test
    void shouldLoginSuccessfully() {

        LoginDTO loginDTO = new LoginDTO("admin", "P@ssw0rd!");
        assertTrue(passwordEncoder.matches("P@ssw0rd!", admin.getPasswordHash()));

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(loginDTO)
                .header("Accept-Language", "pl")
                .post("api/auth/login")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract().response();
        assertNotNull(response.getCookie(AuthConsts.AUTH_COOKIE_NAME));
        assertNotNull(response.getCookie(AuthConsts.REFRESH_COOKIE_NAME));
        String authToken = response.getCookie(AuthConsts.AUTH_COOKIE_NAME);
        assertEquals(admin.getLogin(), authProvider.extractLogin(authToken));
    }

    @Test
    void shouldNotLoginSuccessfully_LoginTooShort() {

        LoginDTO loginDTO = new LoginDTO("a", "P@ssw0rd!");
        RestAssured.given()
                .contentType("application/json")
                .body(loginDTO)
                .header("Accept-Language", "pl")
                .post("api/auth/login")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("invalidParams.reason[0]", org.hamcrest.Matchers.containsString(ValidationConsts.ACCOUNT_LOGIN_TOO_SHORT));

    }


    @Test
    void shouldNotLoginSuccessfully_InvalidLogin() {
        LoginDTO loginDTO = new LoginDTO("nonexistentLogin", "P@ssw0rd!");
        RestAssured.given()
                .contentType("application/json")
                .body(loginDTO)
                .header("Accept-Language", "pl")
                .post("api/auth/login")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body("message", org.hamcrest.Matchers.containsString(I18n.INVALID_LOGIN_OR_PASSWORD));
    }

    @Test
    void shouldNotLoginSuccessfully_InvalidPassword() {
        LoginDTO loginDTO = new LoginDTO("admin", "jdgbhnjdrnhbgh");
        RestAssured.given()
                .contentType("application/json")
                .body(loginDTO)
                .header("Accept-Language", "pl")
                .post("api/auth/login")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body("message", org.hamcrest.Matchers.containsString(I18n.INVALID_LOGIN_OR_PASSWORD));
    }

}
