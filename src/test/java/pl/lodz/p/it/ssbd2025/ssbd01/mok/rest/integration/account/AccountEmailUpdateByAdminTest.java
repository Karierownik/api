package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;


import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateEmailDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

class AccountEmailUpdateByAdminTest extends AccountIntegrationTestBase {

    @Test
    void shouldUpdateEmailByAdmin() {
        String newEmail = "updatedEmail.admin@example.com";
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO(newEmail);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
                .then()
                .statusCode(HttpStatus.OK.value());

        verify(mailService).sendAccountEmailUpdatedInfoMail(eq(newEmail), eq(candidate.getEmail()), any(Locale.class));
        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        assertEquals(newEmail, updatedAccount.getEmail());
    }

    @Test
    void shouldNotUpdateEmailByAdmin_Unauthenticated() {
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO("xyz@hgf.pl");

        RestAssured.given()
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldNotUpdateEmailByAdmin_Unauthorized_ByModerator() {
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO("xyz@hgf.pl");

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldNotUpdateEmailByAdmin_Unauthorized_ByCandidate() {
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO("xyz@hgf.pl");

        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldNotUpdateEmailByAdmin_EmailAlreadyExistsException() {
        String existingEmail = admin.getEmail();
        AccountUpdateEmailDTO accountUpdateEmailDTO = new AccountUpdateEmailDTO(existingEmail);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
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
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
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
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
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
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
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
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_INVALD_FORMAT));
    }
}
