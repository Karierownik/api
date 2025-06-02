package pl.lodz.p.it.ssbd2025.ssbd01.integration.mok.rest.account;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LoginDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.TokenNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders.Base64UUIDencoder;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

class AccountBlockedForInactivityTest extends AccountIntegrationTestBase {

    @Test
    void shouldLogin_BlockedForInactivityException() {
        admin.setBlockedForInactivity(true);
        testService.saveAndFlush(admin);
        LoginDTO loginDTO = new LoginDTO("admin", "P@ssw0rd!");
        assertTrue(passwordEncoder.matches("P@ssw0rd!", admin.getPasswordHash()));
        RestAssured.given()
                .contentType("application/json")
                .body(loginDTO)
                .header("Accept-Language", "pl")
                .post("api/auth/login")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body("message", org.hamcrest.Matchers.containsString("account.blocked.due.to.inactivity.check.email.to.activate"));

        verify(mailService).sendAccountUnblockAfterInactivityMail(eq(admin.getEmail()), any(Locale.class), any(String.class));
    }

    @Test
    void shouldUnblockUser_UserUnblockedSuccessfully() {

        admin.setBlockedForInactivity(true);
        testService.saveAndFlush(admin);

        Token token = new Token(TokenType.UNBLOCK_ACCOUNT, admin, LocalDateTime.now().plusHours(ApplicationConsts.UNBLOCK_AFTER_INACTIVITY_EXPIRATION_HOURS));
        testService.saveAndFlush(token);
        Token foundToken = testService.findByAccountIdAndTokenType(admin.getId(), TokenType.UNBLOCK_ACCOUNT);

        String tokenIdEncoded = Base64UUIDencoder.encode(foundToken.getId());

        RestAssured.given()
                .contentType("application/json")
                .header("Accept-Language", "pl")
                .queryParam("tokenId", tokenIdEncoded)
                .delete("api/accounts/inactivity-block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Account unblockedAdmin = testService.findByLogin(admin.getLogin());
        assertFalse(unblockedAdmin.isBlockedForInactivity());
        UUID adminID = unblockedAdmin.getId();
        assertThrows(TokenNotFoundException.class, () -> testService.findByAccountIdAndTokenType(adminID, TokenType.UNBLOCK_ACCOUNT));
    }

    @Test
    void shouldNotUnblockUser_UserAlreadyUnblocked() {
        Token token = new Token(TokenType.UNBLOCK_ACCOUNT, admin, LocalDateTime.now().plusHours(ApplicationConsts.UNBLOCK_AFTER_INACTIVITY_EXPIRATION_HOURS));
        testService.saveAndFlush(token);
        Token foundToken = testService.findByAccountIdAndTokenType(admin.getId(), TokenType.UNBLOCK_ACCOUNT);
        String tokenIdEncoded = Base64UUIDencoder.encode(foundToken.getId());
        RestAssured.given()
                .contentType("application/json")
                .header("Accept-Language", "pl")
                .queryParam("tokenId", tokenIdEncoded)
                .delete("api/accounts/inactivity-block")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", org.hamcrest.Matchers.containsString("token.already.used.exception"));
    }

    @Test
    void shouldNotUnblockUser_TokenNotFound() {
        String tokenIdEncoded = Base64UUIDencoder.encode(UUID.randomUUID());
        RestAssured.given()
                .contentType("application/json")
                .header("Accept-Language", "pl")
                .queryParam("tokenId", tokenIdEncoded)
                .delete("api/accounts/inactivity-block")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body("message", org.hamcrest.Matchers.containsString("token.not.found.exception"));
    }

}
