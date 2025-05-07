package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountUpdateSelfTest extends AccountIntegrationTestBase {

    @Test
    void shouldUpdateSelfAccountDataAndCheckDb() {
        // 1. Get current self account data to obtain ETag and version
        Response getResponse = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .accept(ContentType.JSON)
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String etag = getResponse.getHeader("ETag");
//        etag = etag.substring(1, etag.length() - 1);
        int version = getResponse.jsonPath().getInt("version");

        System.out.println("ETag: " + etag);
        System.out.println("Version: " + version);

        // 2. Prepare update payload
        String updatePayload = """
            {
              "version": %d,
              "firstName": "AFTER_ENDPOINT_CALL",
              "lastName": "AFTER_ENDPOINT_CALL"
            }
            """.formatted(version);

        // 3. Send PATCH request with If-Match header
        Response patchResponse = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(updatePayload)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        // 4. Assert the update in API response
        assertEquals("AFTER_ENDPOINT_CALL", patchResponse.jsonPath().getString("firstName"));
        assertEquals("AFTER_ENDPOINT_CALL", patchResponse.jsonPath().getString("lastName"));

        // 5. Check the result in the database
        Account updatedAccount = accountService.findByLogin(admin.getLogin())
                .orElseThrow(AccountNotFoundException::new);
        assertEquals("AFTER_ENDPOINT_CALL", updatedAccount.getFirstName());
        assertEquals("AFTER_ENDPOINT_CALL", updatedAccount.getLastName());
    }

    @Test
    void shouldReturnPreconditionFailedOnEtagMismatch() {
        // 1. Get current self account data to obtain ETag and version
        Response getResponse = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .accept(ContentType.JSON)
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String etag = getResponse.getHeader("ETag");
        // etag = etag.substring(1, etag.length() - 1); // remove quotes
        int version = getResponse.jsonPath().getInt("version");

        // 2. Prepare update payload
        String updatePayload = """
        {
          "version": %d,
          "firstName": "SHOULD_NOT_UPDATE",
          "lastName": "SHOULD_NOT_UPDATE"
        }
        """.formatted(version);

        // 3. Send PATCH request with an invalid If-Match header
        String invalidEtag = "invalid_etag_value";
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", invalidEtag)
                .body(updatePayload)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.PRECONDITION_FAILED.value());
    }

}
