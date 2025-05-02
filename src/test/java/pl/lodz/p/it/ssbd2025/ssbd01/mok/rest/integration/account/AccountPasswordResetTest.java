package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.Assertions;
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
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;

class AccountPasswordResetTest extends AccountIntegrationTestBase {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void shouldNotSendPasswordResetMailWhenAccountNotVerifiedTest() {
        Account testAdmin = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        testAdmin.setVerified(false);
        mokAccountRepository.save(testAdmin);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .post(BASE_URI + "/" + admin.getLogin() + "/reset-password")
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", containsString(I18n.ACCOUNT_NOT_VERIFIED_EXCEPTION));


        assertFalse(greenMail.waitForIncomingEmail(3000, 1));
        assertEquals(0, greenMail.getReceivedMessages().length);
    }

    @Test
    void shouldNotSendPasswordResetMailWhenAccountInactiveTest() {
        Account testAdmin = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        testAdmin.setActive(false);
        mokAccountRepository.save(testAdmin);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .post(BASE_URI + "/" + admin.getLogin() + "/reset-password")
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", containsString(I18n.ACCOUNT_INACTIVE_EXCEPTION));


        assertFalse(greenMail.waitForIncomingEmail(3000, 1));
        assertEquals(0, greenMail.getReceivedMessages().length);
    }

    @Test
    void shouldNotSendPasswordResetMailWhenAccountBlockedTest() {
        Account testAdmin = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        testAdmin.setBlockedTill(LocalDateTime.now().plusDays(1));
        mokAccountRepository.save(testAdmin);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .post(BASE_URI + "/" + admin.getLogin() + "/reset-password")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", containsString(I18n.ACCOUNT_BLOCKED_EXCEPTION));


        assertFalse(greenMail.waitForIncomingEmail(3000, 1));
        assertEquals(0, greenMail.getReceivedMessages().length);
    }

    @Test
    void shouldSendPasswordResetMailTest() throws MessagingException {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .post(BASE_URI + "/" + admin.getLogin() + "/reset-password")
                .then()
                .statusCode(HttpStatus.OK.value());


        assertTrue(greenMail.waitForIncomingEmail(3000, 1));
        assertEquals(1, greenMail.getReceivedMessages().length);

        Address[] recipients = greenMail.getReceivedMessages()[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(admin.getEmail(), recipientEmail);
    }

    @Test
    void shouldResetPasswordTest() {

        Token token = new Token(TokenType.PASSWORD_RESET, admin, LocalDateTime.now().plusMinutes(ApplicationConsts.PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES));
        tokenRepository.save(token);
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
        tokenRepository.save(token);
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

}
