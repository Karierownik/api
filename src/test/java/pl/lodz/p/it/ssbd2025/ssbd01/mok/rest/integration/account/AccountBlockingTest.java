package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import com.icegreen.greenmail.store.FolderException;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccountBlockingTest extends AccountIntegrationTestBase {

    @Test
    void shouldBlockAccountTest() throws FolderException {
        greenMail.purgeEmailFromAllMailboxes();

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .put(BASE_URI + "/" + admin.getId() + "/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Account blockedUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        assertFalse(blockedUser.isActive());

        verify(mailService).sendAccountBlockedMail(eq(admin.getEmail()), any(), any(Account.class));
    }


    @Test
    void shouldUnblockAccountTest() {
        Account createdAccount = new Account("test", "test", "test@test.com", "test", "est", "en");
        accountService.createAccountWithRoles(createdAccount, Set.of(RoleName.CANDIDATE));
        accountService.blockAccount(createdAccount.getId());

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .delete(BASE_URI + "/" + createdAccount.getId() + "/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Account unblockedUser = accountService.findByLogin(createdAccount.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertTrue(unblockedUser.isActive());

        verify(mailService).sendAccountUnblockedMail(eq("test@test.com"), any(), any(Account.class));
    }
}
