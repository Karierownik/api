package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountChangePasswordByAdminDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class AccountPasswordChangeTest extends AccountIntegrationTestBase {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void shouldChangePasswordTest() {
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

        verify(mailService, times(1)).sendPasswordChangeMail(
                eq(admin.getEmail()),
                eq(Locale.of(admin.getLanguage())),
                eq(admin.getLogin()),
                any()
        );
    }

    @Test
    void shouldNotChangePassword_NewPasswordIsTheSameAsTheOldPasswordTest() {
        String newPassword = "ufocoreufocore";
        admin.setPasswordHash(passwordEncoder.encode(newPassword));
        testService.saveAndFlush(admin);
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + admin.getId() + "/change-password")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        Account updatedUser = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertTrue(passwordEncoder.matches(newPassword, updatedUser.getPasswordHash()));

        verify(mailService, times(0)).sendPasswordChangeMail(
                eq(admin.getEmail()),
                eq(Locale.of(admin.getLanguage())),
                eq(admin.getLogin()),
                any()
        );
    }

    @Test
    void shouldNotChangePassword_NewPasswordExistsInHistoryTest() {
        String password = "ufocoreufocore";
        String password2 = "ufocoreufocore2";
        admin.setPasswordHash(passwordEncoder.encode(password2));
        admin.getOldPasswordHashes().add(passwordEncoder.encode(password));
        testService.saveAndFlush(admin);

        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(password);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + admin.getId() + "/change-password")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        Account updatedUser = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertTrue(passwordEncoder.matches(password2, updatedUser.getPasswordHash()));

        verify(mailService, times(0)).sendPasswordChangeMail(
                eq(admin.getEmail()),
                eq(Locale.of(admin.getLanguage())),
                eq(admin.getLogin()),
                any()
        );
    }

    @Test
    void shouldNotFindAccountTest() {
        String newPassword = "TestPassword";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + UUID.randomUUID() + "/change-password")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    void shouldNotChangePassword_NewPasswordTooShortTest() {
        String password = "123";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(password);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + admin.getId() + "/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotChangePassword_NewPasswordBlankTest() {
        String password = "            ";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(password);
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + admin.getId() + "/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotChangePassword_NewPasswordTooLongTest() {
        String password = """
       Jestem piramidalnie głupi“ — pomyślał.
        Ale nic mu to nie pomogło.
        --Ja, Roku Pańskiego dwa tysiące dwudziestego piątego""";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(password);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + admin.getId() + "/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }


}
