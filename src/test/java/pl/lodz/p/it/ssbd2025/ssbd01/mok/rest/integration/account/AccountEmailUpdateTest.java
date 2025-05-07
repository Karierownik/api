package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateEmailDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders.Base64UUIDencoder;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountEmailUpdateTest extends AccountIntegrationTestBase {

    @Test
    void shouldSendEmailWithLinkForEmailUpdate() throws MessagingException {
        String newEmail = "new.email@example.com";
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO(newEmail);
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .post(BASE_URI + "/request-email-update")
                .then()
                .statusCode(HttpStatus.OK.value());

//        assertTrue(greenMail.waitForIncomingEmail(10000, 1));
//        Message message = greenMail.getReceivedMessages()[0];
//        Address[] recipients = message.getRecipients(Message.RecipientType.TO);
//        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
//        Assertions.assertEquals(newEmail, recipientEmail);
    }

    @Test
    void shouldNotSendEmailWithLinkForEmailUpdate_EmailAlreadyExistsException() {
        String existingEmail = admin.getEmail();
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO(existingEmail);
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .post(BASE_URI + "/request-email-update")
                .then()
                .statusCode(HttpStatus.CONFLICT.value()); // EmailAlreadyExistsException -> 409
    }

    @Test
    void shouldUpdateEmail() throws Exception {
        String oldEmail = admin.getEmail();
        String newEmail = "another.email@example.com";

        Token token = new Token(newEmail, TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().plusMinutes(10));
        Token createdToken = tokenRepository.saveAndFlush(token);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/update-email?tokenId=" + Base64UUIDencoder.encode(createdToken.getId()))
                .then()
                .statusCode(HttpStatus.OK.value());

        Account updated = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertEquals(newEmail, updated.getEmail());

//        assertTrue(greenMail.waitForIncomingEmail(10000, 1));
//        Message message = greenMail.getReceivedMessages()[0];
//        Address[] recipients = message.getRecipients(Message.RecipientType.TO);
//        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
//        Assertions.assertEquals(oldEmail, recipientEmail);
    }

    @Test
    void shouldNotUpdateEmail_TokenExpiredException() {
        Token expired = new Token("(*)@(*).com", TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().minusMinutes(1));
        tokenRepository.save(expired);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/update-email?tokenId=" + Base64UUIDencoder.encode(expired.getId()))
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value()); // TokenExpiredException -> 400
    }

    @Test
    void shouldNotUpdateEmail_TokenWrongTypeException() {
        Token wrongType = new Token("X@X.com", TokenType.PASSWORD_RESET, admin, LocalDateTime.now().plusMinutes(10));
        tokenRepository.save(wrongType);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/update-email?tokenId=" + Base64UUIDencoder.encode(wrongType.getId()))
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value()); // TokenWrongTypeException -> 400
    }

    @Test
    void shouldNotUpdateEmail_EmailAlreadyExistsException() {
        accountService.createAccountWithRoles(new Account("intruz", "P@ssw0rd!", "existing@example.com", "Polak", "Maly", "PL"), Set.of(RoleName.MODERATOR));
        Token token = new Token("existing@example.com", TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().plusMinutes(10));
        tokenRepository.save(token);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/update-email?tokenId=" + Base64UUIDencoder.encode(token.getId()))
                .then()
                .statusCode(HttpStatus.CONFLICT.value()); // EmailAlreadyExistsException -> 409
    }

    @Test
    void shouldRevokeEmailUpdate() {
        String oldEmail = admin.getEmail();
        admin.setEmail("temp@example.com");
        mokAccountRepository.saveAndFlush(admin);

        Token revokeToken = new Token(oldEmail, TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().plusHours(2));
        tokenRepository.save(revokeToken);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/revoke-email-update?tokenId=" + Base64UUIDencoder.encode(revokeToken.getId()))
                .then()
                .statusCode(HttpStatus.OK.value());

        Account updated = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertEquals(oldEmail, updated.getEmail());
    }

    @Test
    void shouldNotRevokeEmailUpdate_TokenExpiredException() {
        Token expired = new Token("old@example.com", TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().minusMinutes(5));
        tokenRepository.save(expired);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/revoke-email-update?tokenId=" + Base64UUIDencoder.encode(expired.getId()))
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldRevokeEmailUpdate_TokenWrongTypeException() {
        Token wrongType = new Token("x@example.com", TokenType.PASSWORD_RESET, admin, LocalDateTime.now().plusMinutes(10));
        tokenRepository.save(wrongType);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/revoke-email-update?tokenId=" + Base64UUIDencoder.encode(wrongType.getId()))
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldRevokeEmailUpdate_EmailAlreadyExistsException() {
        String conflictingEmail = "conflict@example.com";
        accountService.createAccountWithRoles(new Account("intruz", "P@ssw0rd!", conflictingEmail, "Polak", "Maly", "PL"), Set.of(RoleName.MODERATOR));

        Token token = new Token(conflictingEmail, TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().plusMinutes(10));
        tokenRepository.save(token);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/revoke-email-update?tokenId=" + Base64UUIDencoder.encode(token.getId()))
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldUpdateEmailByAdmin() {
        Account account = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        Account createdUser = accountService.createAccountWithRoles(account, Set.of(RoleName.CANDIDATE));

        String newEmail = "updatedEmail.admin@example.com";
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO(newEmail);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .patch(BASE_URI + "/" + createdUser.getId() + "/update-email")
                .then()
                .statusCode(HttpStatus.OK.value());

        Account updated = accountService.findByLogin(createdUser.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertEquals(newEmail, updated.getEmail());

//        assertTrue(greenMail.waitForIncomingEmail(15000, 2));
    }

    @Test
    void shouldNotUpdateEmailByAdmin_EmailAlreadyExistsException() {
        Account account = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        Account createdUser = accountService.createAccountWithRoles(account, Set.of(RoleName.CANDIDATE));

        String existingEmail = admin.getEmail();
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO(existingEmail);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .patch(BASE_URI + "/" + createdUser.getId() + "/update-email")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }
}
