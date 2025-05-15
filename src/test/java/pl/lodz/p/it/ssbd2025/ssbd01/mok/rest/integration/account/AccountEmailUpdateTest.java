package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateEmailDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders.Base64UUIDencoder;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

class AccountEmailUpdateTest extends AccountIntegrationTestBase {

    @Test
    void shouldSendEmailWithLinkForEmailUpdate() {
        String newEmail = "new.email@example.com";
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO(newEmail);
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .post(BASE_URI + "/self/request-email-update")
                .then()
                .statusCode(HttpStatus.OK.value());

        verify(mailService).sendEmailUpdateMail(eq(newEmail), any(Locale.class), any(String.class));
    }

    @Test
    void shouldNotSendEmailWithLinkForEmailUpdate_EmailAlreadyExistsException() {
        String existingEmail = admin.getEmail();
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO(existingEmail);
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .post(BASE_URI + "/self/request-email-update")
                .then()
                .statusCode(HttpStatus.CONFLICT.value()); // EmailAlreadyExistsException -> 409
    }

    @Test
    void shouldUpdateEmail() throws Exception {
        String oldEmail = admin.getEmail();
        String newEmail = "another.email@example.com";

        Token token = new Token(newEmail, TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().plusMinutes(10));
        Token createdToken = testService.saveAndFlush(token);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/update-email?tokenId=" + Base64UUIDencoder.encode(createdToken.getId()))
                .then()
                .statusCode(HttpStatus.OK.value());

        verify(mailService).sendEmailRevokeMail(eq(oldEmail), any(Locale.class), any(String.class));
        Account updated = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertEquals(newEmail, updated.getEmail());
    }

    @Test
    void shouldNotUpdateEmail_TokenExpiredException() {
        Token expiredToken = new Token("(*)@(*).com", TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().minusMinutes(1));
        testService.saveAndFlush(expiredToken);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/update-email?tokenId=" + Base64UUIDencoder.encode(expiredToken.getId()))
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value()); // TokenExpiredException -> 400
    }

    @Test
    void shouldNotUpdateEmail_TokenNotFoundException() {
        Token tokenOfWrongType = new Token("X@X.com", TokenType.PASSWORD_RESET, admin, LocalDateTime.now().plusMinutes(10));
        testService.saveAndFlush(tokenOfWrongType);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/update-email?tokenId=" + Base64UUIDencoder.encode(tokenOfWrongType.getId()))
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value()); // TokenNotFoundException -> 404
    }

    @Test
    void shouldNotUpdateEmail_EmailAlreadyExistsException() {
        accountService.createAccountWithRoles(new Account("intruz", "P@ssw0rd!", "existing@example.com", "Polak", "Maly", "PL"), Set.of(RoleName.MODERATOR));
        Token token = new Token("existing@example.com", TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().plusMinutes(10));
        testService.saveAndFlush(token);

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
        testService.saveAndFlush(admin);

        Token revokeToken = new Token(oldEmail, TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().plusHours(2));
        testService.saveAndFlush(revokeToken);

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
        testService.saveAndFlush(expired);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/revoke-email-update?tokenId=" + Base64UUIDencoder.encode(expired.getId()))
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldRevokeEmailUpdate_TokenNotFoundException() {
        Token wrongType = new Token("x@example.com", TokenType.PASSWORD_RESET, admin, LocalDateTime.now().plusMinutes(10));
        testService.saveAndFlush(wrongType);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/revoke-email-update?tokenId=" + Base64UUIDencoder.encode(wrongType.getId()))
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    void shouldRevokeEmailUpdate_EmailAlreadyExistsException() {
        String conflictingEmail = "conflict@example.com";
        accountService.createAccountWithRoles(new Account("intruz", "P@ssw0rd!", conflictingEmail, "Polak", "Maly", "PL"), Set.of(RoleName.MODERATOR));

        Token token = new Token(conflictingEmail, TokenType.CHANGE_EMAIL, admin, LocalDateTime.now().plusMinutes(10));
        testService.saveAndFlush(token);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .patch(BASE_URI + "/revoke-email-update?tokenId=" + Base64UUIDencoder.encode(token.getId()))
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldNotUpdateEmailByAdmin_BlankEmail() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body("{}")
                .post(BASE_URI + "/self/request-email-update")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_BLANK));
    }

    @Test
    void shouldNotUpdateEmailByAdmin_EmailInvalid() {
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO("invalidEmail");

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .post(BASE_URI + "/self/request-email-update")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_INVALD_FORMAT));
    }

    @Test
    void shouldNotUpdateEmailByAdmin_EmailMissingAtSymbol() {
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO("userexample.com");

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .post(BASE_URI + "/self/request-email-update")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_INVALD_FORMAT));
    }

    @Test
    void shouldNotUpdateEmailByAdmin_EmailMissingDomainName() {
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO("user@.com");

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .post(BASE_URI + "/self/request-email-update")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_INVALD_FORMAT));
    }

}
