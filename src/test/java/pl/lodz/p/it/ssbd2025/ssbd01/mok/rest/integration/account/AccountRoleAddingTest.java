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
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import java.util.List;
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
class AccountRoleAddingTest extends AccountIntegrationTestBase {

    @Test
    void shouldAddNewRoleToAccountTest() throws MessagingException {
        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount = accountService.createAccountWithRoles(testAccount, Set.of(RoleName.CANDIDATE));
        assertTrue(greenMail.waitForIncomingEmail(5000, 1));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + testAccount.getId() + "/add-role")
                .then()
                .statusCode(HttpStatus.OK.value());

        assertTrue(greenMail.waitForIncomingEmail(10000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertTrue(messages.length > 0);
        Address[] recipients = messages[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(testAccount.getEmail(), recipientEmail);

        testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
        assertTrue(roleNames.contains(RoleName.MODERATOR));
    }

    @Test
    void shouldNotAddExistingRoleToAccountTest() {
        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount = accountService.createAccountWithRoles(testAccount, Set.of(RoleName.CANDIDATE));
        assertTrue(greenMail.waitForIncomingEmail(5000, 1));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "CANDIDATE")
                .post(BASE_URI + "/" + testAccount.getId() + "/add-role")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
    }

    @Test
    void shouldRemoveRoleFromAccountTest() throws MessagingException {
        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount = accountService.createAccountWithRoles(testAccount, Set.of(RoleName.CANDIDATE, RoleName.MODERATOR));
        assertTrue(greenMail.waitForIncomingEmail(5000, 1));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .delete(BASE_URI + "/" + testAccount.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.OK.value());

        assertTrue(greenMail.waitForIncomingEmail(10000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertTrue(messages.length > 0);
        Address[] recipients = messages[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(testAccount.getEmail(), recipientEmail);

        testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertFalse(roleNames.contains(RoleName.MODERATOR));
        assertTrue(roleNames.contains(RoleName.CANDIDATE));
    }

    @Test
    void shouldNotRemoveNonExistingRoleFromAccountTest() {
        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount.setActive(true);
        testAccount.setVerified(true);
        testAccount = accountService.createAccountWithRoles(testAccount, Set.of(RoleName.CANDIDATE));
        assertTrue(greenMail.waitForIncomingEmail(5000, 1));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .delete(BASE_URI + "/" + testAccount.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();
        assertTrue(roleNames.contains(RoleName.CANDIDATE));
    }

}
