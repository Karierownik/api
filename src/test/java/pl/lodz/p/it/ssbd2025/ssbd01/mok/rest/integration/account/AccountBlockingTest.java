package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import com.icegreen.greenmail.store.FolderException;
import io.restassured.RestAssured;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.mail.host=localhost",
        "spring.mail.port=3025",
        "spring.mail.protocol=smtp",
        "spring.mail.username=",  // clear auth
        "spring.mail.password="
})
class AccountBlockingTest extends AccountIntegrationTestBase {

    @Test
    void shouldBlockAccountTest() throws MessagingException, FolderException {
        greenMail.purgeEmailFromAllMailboxes();
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .put(BASE_URI + "/" + admin.getId() + "/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Account blockedUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        assertFalse(blockedUser.isActive());

//        assertTrue(greenMail.waitForIncomingEmail(8000, 1));
//        Assertions.assertEquals(1, greenMail.getReceivedMessages().length);
//
//        Address[] recipients = greenMail.getReceivedMessages()[0].getRecipients(Message.RecipientType.TO);
//        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
//        Assertions.assertEquals(admin.getEmail(), recipientEmail);
    }


    @Test
    void shouldUnblockAccountTest() throws MessagingException {
        Account createdAccount = new Account("test", "test", "test@test.com", "test", "est", "en");
        accountService.createAccountWithRoles(createdAccount, Set.of(RoleName.CANDIDATE));
//        assertTrue(greenMail.waitForIncomingEmail(8000, 1));
        accountService.blockAccount(createdAccount.getId());
//        assertTrue(greenMail.waitForIncomingEmail(8000, 1));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .delete(BASE_URI + "/" + createdAccount.getId() + "/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Account unblockedUser = accountService.findByLogin(createdAccount.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertTrue(unblockedUser.isActive());

//        assertTrue(greenMail.waitForIncomingEmail(8000, 1));
//        MimeMessage[] messages = greenMail.getReceivedMessages();
//        assertTrue(messages.length > 0);
//        Address[] recipients = messages[0].getRecipients(Message.RecipientType.TO);
//        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
//        Assertions.assertEquals(createdAccount.getEmail(), recipientEmail);
    }
}
