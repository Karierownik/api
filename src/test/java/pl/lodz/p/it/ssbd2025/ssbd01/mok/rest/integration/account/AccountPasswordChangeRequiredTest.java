package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountChangePasswordByAdminDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LoginDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.AuthConsts;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;


class AccountPasswordChangeRequiredTest extends AccountIntegrationTestBase {

    @Test
    void shouldNotAuthenticate_PasswordChangeRequired() {
        Account account = testService.createAccountWithPasswordChangeRequired();

        LoginDTO loginDTO = new LoginDTO(account.getLogin(), "P@ssw0rd!");

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(loginDTO)
                .header("Accept-Language", "pl")
                .post("api/auth/login")
                .then()
                .statusCode(HttpStatus.ACCEPTED.value())
                .extract().response();

        assertNull(response.getCookie(AuthConsts.AUTH_COOKIE_NAME));
        assertNull(response.getCookie(AuthConsts.REFRESH_COOKIE_NAME));
        assertNotNull(response.getCookie(AuthConsts.PASSWORD_CHANGE_COOKIE_NAME));
        String passwordChangeToken = response.getCookie(AuthConsts.PASSWORD_CHANGE_COOKIE_NAME);
        assertEquals(account.getLogin(), authProvider.extractLogin(passwordChangeToken));
    }

    @Test
    void shouldSetPasswordChangeRequired_Registering() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, testEmail, testFirstName, testLastName, testLocation);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        verify(mailService).sendAccountCreatedVerificationMail(eq(testEmail), any(Locale.class), any(String.class));
        Account testAccount = testService.findByLogin(testLogin);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
        assertTrue(testAccount.isPasswordChangeRequired());
    }

    @Test
    void shouldSetPasswordChangeRequired_ChangingPasswordByAdmin() {
        String newPassword = "TestPassword";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + admin.getId() + "/change-password")
                .then()
                .statusCode(HttpStatus.OK.value());

        Account updatedUser = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertTrue(passwordEncoder.matches(newPassword, updatedUser.getPasswordHash()));
        assertTrue(updatedUser.isPasswordChangeRequired());
    }

    @Test
    void shouldChangePasswordWithPasswordChangeCookie() {
        Account account = testService.createAccountWithPasswordChangeRequired();
        String newPassword = "TestPassword";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(newPassword);

        Cookie passwordChangeCookie = authProvider.createPasswordChangeCookie(account);

        RestAssured.given()
                .cookie(passwordChangeCookie.getName(), passwordChangeCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post("api/auth/password-change")
                .then()
                .statusCode(HttpStatus.OK.value());

        Account updatedUser = testService.findByLogin(account.getLogin());
        assertTrue(passwordEncoder.matches(newPassword, updatedUser.getPasswordHash()));
        assertFalse(updatedUser.isPasswordChangeRequired());
    }

    @Test
    void shouldChangePassword_PasswordChangeCookieAbsent() {
        Account account = testService.createAccountWithPasswordChangeRequired();
        String newPassword = "TestPassword";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(newPassword);


        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post("api/auth/password-change")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        Account updatedUser = testService.findByLogin(account.getLogin());
        assertEquals(account.getPasswordHash(), updatedUser.getPasswordHash());
        assertTrue(updatedUser.isPasswordChangeRequired());
    }

}
