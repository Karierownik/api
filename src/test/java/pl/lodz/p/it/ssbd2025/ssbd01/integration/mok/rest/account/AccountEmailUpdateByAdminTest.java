package pl.lodz.p.it.ssbd2025.ssbd01.integration.mok.rest.account;


import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateEmailDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.ACCOUNT_EMAIL_BLANK;
import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.ACCOUNT_EMAIL_INVALID_FORMAT;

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

    private static Stream<Arguments> invalidArguments() {
        return Stream.of(
                Arguments.of(new AccountUpdateEmailDTO(""), ACCOUNT_EMAIL_BLANK),
                Arguments.of(new AccountUpdateEmailDTO("invalidEmail"), ACCOUNT_EMAIL_INVALID_FORMAT),
                Arguments.of(new AccountUpdateEmailDTO("userexample.com"), ACCOUNT_EMAIL_INVALID_FORMAT),
                Arguments.of(new AccountUpdateEmailDTO("user@.com"), ACCOUNT_EMAIL_INVALID_FORMAT)
        );
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("invalidArguments")
    void shouldNotUpdateEmailByAdmin_InvalidEmail(AccountUpdateEmailDTO accountUpdateEmailDTO, String expectedErrorMessage) {
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .contentType(ContentType.JSON)
                .body(accountUpdateEmailDTO)
                .patch(BASE_URI + "/" + candidate.getId() + "/update-email")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("invalidParams.reason", Matchers.hasItem(expectedErrorMessage));
    }
}
