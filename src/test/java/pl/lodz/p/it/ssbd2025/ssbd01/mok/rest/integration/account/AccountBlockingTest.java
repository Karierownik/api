package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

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
    void shouldBlockAccountTest() throws MessagingException {
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .put(BASE_URI + "/" + admin.getLogin() + "/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Account blockedUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        assertFalse(blockedUser.isActive());

        assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        Assertions.assertEquals(1, greenMail.getReceivedMessages().length);

        Address[] recipients = greenMail.getReceivedMessages()[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(admin.getEmail(), recipientEmail);
    }


    @Test
    void shouldUnblockAccountTest() throws MessagingException {
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .delete(BASE_URI + "/" + admin.getLogin() + "/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Account unblockedUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        assertTrue(unblockedUser.isActive());

        assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertTrue(messages.length > 0);
        Address[] recipients = messages[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(admin.getEmail(), recipientEmail);
    }
}
