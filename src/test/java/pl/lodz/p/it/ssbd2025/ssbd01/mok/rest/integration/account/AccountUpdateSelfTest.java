package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateSelfInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountUpdateSelfTest extends AccountIntegrationTestBase {

    @Test
    void shouldUpdateSelfAccountDataAndCheckDb() {

        Response getResponse = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .accept(ContentType.JSON)
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String etag = getResponse.getHeader("ETag");
        Long version = getResponse.jsonPath().getLong("version");

        AccountUpdateSelfInfoDTO accountUpdateSelfInfoDTO = new AccountUpdateSelfInfoDTO(
                version,
                "AFTER_ENDPOINT_CALL",
                "AFTER_ENDPOINT_CALL"
        );

        Response patchResponse = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(accountUpdateSelfInfoDTO)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        assertEquals("AFTER_ENDPOINT_CALL", patchResponse.jsonPath().getString("firstName"));
        assertEquals("AFTER_ENDPOINT_CALL", patchResponse.jsonPath().getString("lastName"));

        Account updatedAccount = accountService.findByLogin(admin.getLogin())
                .orElseThrow(AccountNotFoundException::new);

        assertEquals("AFTER_ENDPOINT_CALL", updatedAccount.getFirstName());
        assertEquals("AFTER_ENDPOINT_CALL", updatedAccount.getLastName());
    }

    @Test
    void shouldReturnPreconditionFailedOnEtagMismatch() {

        Response getResponse = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .accept(ContentType.JSON)
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        Long version = getResponse.jsonPath().getLong("version");

        AccountUpdateSelfInfoDTO accountUpdateSelfInfoDTO = new AccountUpdateSelfInfoDTO(
                version,
                "AFTER_ENDPOINT_CALL",
                "AFTER_ENDPOINT_CALL"
        );

        String invalidEtag = "invalid_etag_value";

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", invalidEtag)
                .body(accountUpdateSelfInfoDTO)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.PRECONDITION_FAILED.value());
    }

    @Test
    void shouldNotUpdateAccountDueToVersionMismatch() {

        Response getResponse = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .accept(ContentType.JSON)
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String etag = getResponse.getHeader("ETag");
        Long version = getResponse.jsonPath().getLong("version");

        AccountUpdateSelfInfoDTO accountUpdateSelfInfoDTO = new AccountUpdateSelfInfoDTO(
                version,
                "AFTER_ENDPOINT_CALL",
                "AFTER_ENDPOINT_CALL"
        );

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(accountUpdateSelfInfoDTO)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value());

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(accountUpdateSelfInfoDTO)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", containsString(I18n.OPTIMISTIC_LOCK_EXCEPTION));
    }
}
