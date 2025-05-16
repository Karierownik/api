package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

class AccountBlockingTest extends AccountIntegrationTestBase {

    //Blocking

    @Test
    void shouldNotBlockAccount_NoAuthenticationTest() {
        RestAssured.given()
                .header("Accept-Language", "en")
                .put(BASE_URI + "/" + admin.getId() + "/block")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        Account notBlockedUser = testService.findByLogin(admin.getLogin());
        assertTrue(notBlockedUser.isActive());
    }

    @Test
    void shouldNotBlockAccount_NotAuthorizedTest() {
        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("Accept-Language", "en")
                .put(BASE_URI + "/" + admin.getId() + "/block")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("Accept-Language", "en")
                .put(BASE_URI + "/" + admin.getId() + "/block")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        Account notBlockedUser = testService.findByLogin(admin.getLogin());
        assertTrue(notBlockedUser.isActive());
    }


    @Test
    void shouldNotBlockAccount_NoResourceTest() {
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .put(BASE_URI + "/" + UUID.randomUUID() + "/block")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

    }

    @Test
    void shouldBlockAccountTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .put(BASE_URI + "/" + admin.getId() + "/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Account blockedUser = testService.findByLogin("admin");
        assertFalse(blockedUser.isActive());

        verify(mailService).sendAccountBlockedMail(eq(admin.getEmail()), any(), any(Account.class));
    }

    //Unblocking


    @Test
    void shouldNotUnblockAccount_NoAuthenticationTest() {
        Account createdAccount = new Account("test", "test", "test@test.com", "test", "est", "en");
        createdAccount.setActive(false);
        testService.createAccountWithRoles(createdAccount, Set.of(RoleName.CANDIDATE));

        RestAssured.given()
                .header("Accept-Language", "en")
                .delete(BASE_URI + "/" + createdAccount.getId() + "/block")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        Account notUnblockedUser = testService.findByLogin(createdAccount.getLogin());
        assertFalse(notUnblockedUser.isActive());
    }

    @Test
    void shouldUnblockAccountTest() {
        Account createdAccount = new Account("test", "test", "test@test.com", "test", "est", "en");
        createdAccount.setActive(false);
        testService.createAccountWithRoles(createdAccount, Set.of(RoleName.CANDIDATE));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .delete(BASE_URI + "/" + createdAccount.getId() + "/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Account unblockedUser = testService.findByLogin(createdAccount.getLogin());
        assertTrue(unblockedUser.isActive());

        verify(mailService).sendAccountUnblockedMail(eq("test@test.com"), any(), any(Account.class));
    }

    @Test
    void shouldNotUnblockAccount_NoResourceTest() {
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .delete(BASE_URI + "/" + UUID.randomUUID() + "/block")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

    }

    @Test
    void shouldNotUnblockAccount_NotAuthorizedTest() {
        Account createdAccount = new Account("test", "test", "test@test.com", "test", "est", "en");
        createdAccount.setActive(false);
        testService.createAccountWithRoles(createdAccount, Set.of(RoleName.CANDIDATE));

        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("Accept-Language", "en")
                .delete(BASE_URI + "/" + admin.getId() + "/block")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("Accept-Language", "en")
                .delete(BASE_URI + "/" + admin.getId() + "/block")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        Account notUnblockedUser = testService.findByLogin(createdAccount.getLogin());
        assertFalse(notUnblockedUser.isActive());
    }


}
