package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountChangeSelfPasswordDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountPasswordSelfChangeTest extends AccountIntegrationTestBase {

    @Autowired
    PasswordEncoder passwordEncoder;

    // TODO: Add tests that check whether validation is working (sending empty/not fulfilling passwords)

    @Test
    void shouldChangeOwnPassword() {
        String oldPassword = "OldPassword123!";
        String newPassword = "NewPassword123!";

        Account account = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        account.setPasswordHash(passwordEncoder.encode(oldPassword));
        testService.saveAndFlush(account);


        AccountChangeSelfPasswordDTO dto = new AccountChangeSelfPasswordDTO(oldPassword, newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.OK.value());

        Account updated = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertTrue(passwordEncoder.matches(newPassword, updated.getPasswordHash()));
    }

    @Test
    void shouldNotChangeOwnPassword_WrongOldPassword() {
        String oldPassword = "OldPassword123!";
        String wrongOldPassword = "WrongPassword!";
        String newPassword = "AnotherPassword123!";

        Account account = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        account.setPasswordHash(passwordEncoder.encode(oldPassword));
        testService.saveAndFlush(account);

        AccountChangeSelfPasswordDTO dto = new AccountChangeSelfPasswordDTO(wrongOldPassword, newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        Account updated = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        // Password should remain unchanged
        assertFalse(passwordEncoder.matches(newPassword, updated.getPasswordHash()));
        assertTrue(passwordEncoder.matches(oldPassword, updated.getPasswordHash()));
    }

    @Test
    void shouldNotChangeOwnPassword_NewPasswordExistsInHistoryTest() {
        String password = "ufocoreufocore";
        String password2 = "ufocoreufocore2";

        Account account = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        account.setPasswordHash(passwordEncoder.encode(password));
        testService.saveAndFlush(account);

        accountService.changePassword(admin.getId(), password2);

        AccountChangeSelfPasswordDTO accountChangePasswordByAdminDTO = new AccountChangeSelfPasswordDTO(password2, password);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        Account updatedUser = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertTrue(passwordEncoder.matches(password2, updatedUser.getPasswordHash()));
    }

    @Test
    void shouldFailToChangeOwnPasswordWithoutAuthCookie() {
        String oldPassword = "OldPassword123!";
        String newPassword = "NewPassword123!";

        Account account = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        account.setPasswordHash(passwordEncoder.encode(oldPassword));
        testService.saveAndFlush(account);

        AccountChangeSelfPasswordDTO dto = new AccountChangeSelfPasswordDTO(oldPassword, newPassword);

        RestAssured.given()
                // No auth cookie
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldNotChangePassword_NewPasswordTooShortTest() {
        String oldPassword = "OldPassword123!";
        String newPassword = "kom";

        Account account = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        account.setPasswordHash(passwordEncoder.encode(oldPassword));
        testService.saveAndFlush(account);

        AccountChangeSelfPasswordDTO dto = new AccountChangeSelfPasswordDTO(oldPassword, newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotChangePassword_NewPasswordBlankTest() {
        String oldPassword = "OldPassword123!";
        String newPassword = "                                  ";

        Account account = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        account.setPasswordHash(passwordEncoder.encode(oldPassword));
        testService.saveAndFlush(account);

        AccountChangeSelfPasswordDTO dto = new AccountChangeSelfPasswordDTO(oldPassword, newPassword);
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotChangePassword_NewPasswordTooLongTest() {
        String oldPassword = "OldPassword123!";

        Account account = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        account.setPasswordHash(passwordEncoder.encode(oldPassword));
        testService.saveAndFlush(account);

        String newPassword = """
                W brzuchu Czerwiakowa coś się oberwało.
        Nic nie widząc i nie słysząc, cofnął się ku drzwiom i wyszedł…
        Powlókł się machinalne do domu i nie zdejmując munduru, położył się na kanapie i… umarł.""";
        AccountChangeSelfPasswordDTO dto = new AccountChangeSelfPasswordDTO(oldPassword, newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotChangePassword_OldNasswordTooShortTest() {
        String oldPassword = "ufo";
        String newPassword = "NewPassword123!";

        AccountChangeSelfPasswordDTO dto = new AccountChangeSelfPasswordDTO(oldPassword, newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotChangePassword_OldPasswordBlankTest() {
        String oldPassword = "                                               ";
        String newPassword = "NewPassword123!";

        AccountChangeSelfPasswordDTO dto = new AccountChangeSelfPasswordDTO(oldPassword, newPassword);
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotChangePassword_OldPasswordTooLongTest() {
        String newPassword = "NewPassword123!";


        String oldPassword = """
                 Gdzie Grzegorz?
                 GRZEGORZ:  Nieszczęście! Oh nieszczęście! panicz się zastrzelił!…
                """;
        AccountChangeSelfPasswordDTO dto = new AccountChangeSelfPasswordDTO(oldPassword, newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/change-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

}
