package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdatePasswordDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders.Base64UUIDencoder;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AccountPasswordResetTest extends AccountIntegrationTestBase {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void shouldNotSendPasswordResetMailWhenAccountNotVerifiedTest() {
        Account testAdmin = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        testAdmin.setVerified(false);
        testService.saveAndFlush(testAdmin);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .post(BASE_URI + "/" + admin.getLogin() + "/reset-password")
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", containsString(I18n.ACCOUNT_NOT_VERIFIED_EXCEPTION));

        verify(mailService, times(0)).sendPasswordResetMail(
                any(),
                any(),
                any()
        );
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldNotSendPasswordResetMailWhenAccountInactiveTest() {
        Account testAdmin = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        testAdmin.setActive(false);
        testService.saveAndFlush(testAdmin);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .post(BASE_URI + "/" + admin.getLogin() + "/reset-password")
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", containsString(I18n.ACCOUNT_INACTIVE_EXCEPTION));

        verify(mailService, times(0)).sendPasswordResetMail(
                any(),
                any(),
                any()
        );
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldNotSendPasswordResetMailWhenAccountBlockedTest() {
        Account testAdmin = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        testAdmin.setBlockedTill(LocalDateTime.now().plusDays(1));
        testService.saveAndFlush(testAdmin);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .post(BASE_URI + "/" + admin.getLogin() + "/reset-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", containsString(I18n.ACCOUNT_BLOCKED_EXCEPTION));

        verify(mailService, times(0)).sendPasswordResetMail(
                any(),
                any(),
                any()
        );
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldSendPasswordResetMailTest() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .post(BASE_URI + "/" + admin.getLogin() + "/reset-password")
                .then()
                .statusCode(HttpStatus.OK.value());

        verify(mailService, times(1)).sendPasswordResetMail(
                eq(admin.getEmail()),
                eq(Locale.of(admin.getLanguage())),
                any()
        );
    }

    @Test
    void shouldResetPasswordTest() {

        Token token = new Token(TokenType.PASSWORD_RESET, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES));
        testService.saveAndFlush(token);
        String encodedTokenId = Base64UUIDencoder.encode(token.getId());

        String newPassword = "newPassword123";
        AccountUpdatePasswordDTO accountUpdatePasswordDTO = new AccountUpdatePasswordDTO(newPassword, encodedTokenId);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountUpdatePasswordDTO)
                .post(BASE_URI + "/reset-password")
                .then()
                .statusCode(HttpStatus.OK.value());

        Account updatedAccount = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);

        assertTrue(passwordEncoder.matches(newPassword, updatedAccount.getPasswordHash()));
    }

    @Test
    void shouldNotResetPasswordWhenTokenExpiredTest() {

        Token token = new Token(TokenType.PASSWORD_RESET, admin, LocalDateTime.now().minusMinutes(1));
        testService.saveAndFlush(token);
        String encodedTokenId = Base64UUIDencoder.encode(token.getId());

        String newPassword = "newPassword123";
        AccountUpdatePasswordDTO accountUpdatePasswordDTO = new AccountUpdatePasswordDTO(newPassword, encodedTokenId);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountUpdatePasswordDTO)
                .post(BASE_URI + "/reset-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", containsString(I18n.TOKEN_EXPIRED_EXCEPTION));

        Account updatedAccount = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);

        assertFalse(passwordEncoder.matches(newPassword, updatedAccount.getPasswordHash()));
    }

    @Test
    void shouldNotResetPasswordWhenTokenNotFoundTest() {
        String newPassword = "newPassword123";
        String invalidTokenId = Base64UUIDencoder.encode(UUID.randomUUID());
        AccountUpdatePasswordDTO accountUpdatePasswordDTO = new AccountUpdatePasswordDTO(newPassword, invalidTokenId);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountUpdatePasswordDTO)
                .post(BASE_URI + "/reset-password")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body("message", containsString(I18n.TOKEN_NOT_FOUND_EXCEPTION));

        Account updatedAccount = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);

        assertFalse(passwordEncoder.matches(newPassword, updatedAccount.getPasswordHash()));
    }

    @Test
    void shouldNotResetPasswordWhenPasswordHaveBeenUsedBeforeTest() {
        String newPassword = "newPassword123";
        Account testAdmin = new Account("Nowy", passwordEncoder.encode("P@ssword"), "Adam", "Adamski", "adam@gmail.com", "EN");
        testAdmin.setActive(true);
        testAdmin.setVerified(true);
        testAdmin.getOldPasswordHashes().add(passwordEncoder.encode(newPassword));
        testService.saveAndFlush(testAdmin);

        Token token = new Token(TokenType.PASSWORD_RESET, testAdmin, LocalDateTime.now().plusMinutes(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES));
        testService.saveAndFlush(token);
        String encodedTokenId = Base64UUIDencoder.encode(token.getId());
        AccountUpdatePasswordDTO accountUpdatePasswordDTO = new AccountUpdatePasswordDTO(newPassword, encodedTokenId);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountUpdatePasswordDTO)
                .post(BASE_URI + "/reset-password")
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", containsString(I18n.PASSWORD_HAVE_BEEN_USED_BEFORE_EXCEPTION));

        Account updatedAccount = accountService.findByLogin(testAdmin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertFalse(passwordEncoder.matches(newPassword, updatedAccount.getPasswordHash()));
        assertTrue(passwordEncoder.matches("P@ssword", updatedAccount.getPasswordHash()));
    }

    @Test
    void shouldNotResetPasswordWhenPasswordIsCurrentlyUsedTest() {
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        testService.saveAndFlush(admin);
        Token token = new Token(TokenType.PASSWORD_RESET, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES));
        testService.saveAndFlush(token);
        String encodedTokenId = Base64UUIDencoder.encode(token.getId());
        AccountUpdatePasswordDTO accountUpdatePasswordDTO = new AccountUpdatePasswordDTO("P@ssw0rd!", encodedTokenId);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountUpdatePasswordDTO)
                .post(BASE_URI + "/reset-password")
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", containsString(I18n.PASSWORD_HAVE_BEEN_USED_BEFORE_EXCEPTION));

        Account updatedAccount = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertTrue(passwordEncoder.matches("P@ssw0rd!", updatedAccount.getPasswordHash()));
    }
}
