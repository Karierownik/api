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
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountChangePasswordByAdminDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AccountPasswordChangeTest extends AccountIntegrationTestBase {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void shouldChangePasswordTest() {
        String newPassword = "TestPassword";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + admin.getId() + "/change-password")
                .then()
                .statusCode(HttpStatus.OK.value());

        Account updatedUser = accountService.findByLogin(admin.getLogin()).orElseThrow(AccountNotFoundException::new);
        assertTrue(passwordEncoder.matches(newPassword, updatedUser.getPasswordHash()));
    }

    @Test
    void shouldSendEmailConfirmationTest() throws MessagingException {
        String newPassword = "TestPassword";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + admin.getId() + "/change-password")
                .then()
                .statusCode(HttpStatus.OK.value());

        assertTrue(greenMail.waitForIncomingEmail(8000, 1));
        assertEquals(1, greenMail.getReceivedMessages().length);

        Address[] recipients = greenMail.getReceivedMessages()[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(admin.getEmail(), recipientEmail);
    }

    @Test
    void shouldNotFoundAccountTest() {
        String newPassword = "TestPassword";
        AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO = new AccountChangePasswordByAdminDTO(newPassword);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountChangePasswordByAdminDTO)
                .post(BASE_URI + "/" + UUID.randomUUID() + "/change-password")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

}
