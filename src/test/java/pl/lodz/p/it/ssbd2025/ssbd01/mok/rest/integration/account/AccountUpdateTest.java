package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ResponseBodyExtractionOptions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateSelfInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountUpdateTest extends AccountIntegrationTestBase {

    // TODO: Add tests that check whether validation is working (sending empty body)

    @Test
    void shouldReturnBadRequestWithSpecificValidationMessagesWhenSelfUpdateValidationFails() {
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

        // 1. Empty body (both fields missing)
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body("{}")
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItems(
                        ValidationConsts.ACCOUNT_FIRST_NAME_BLANK,
                        ValidationConsts.ACCOUNT_LAST_NAME_BLANK
                ));

        // 2. Blank firstName
        AccountUpdateSelfInfoDTO blankFirstName = new AccountUpdateSelfInfoDTO(version, "   ", "ValidLastName");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(blankFirstName)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_BLANK));

        // 3. Blank lastName
        AccountUpdateSelfInfoDTO blankLastName = new AccountUpdateSelfInfoDTO(version, "ValidFirstName", "   ");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(blankLastName)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_BLANK));

        // 4. Too short firstName
        AccountUpdateSelfInfoDTO shortFirstName = new AccountUpdateSelfInfoDTO(version, "A", "ValidLastName");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(shortFirstName)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_TOO_SHORT));

        // 5. Too short lastName
        AccountUpdateSelfInfoDTO shortLastName = new AccountUpdateSelfInfoDTO(version, "ValidFirstName", "A");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(shortLastName)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_TOO_SHORT));

        // 6. Too long firstName
        String longFirstName = "F".repeat(ValidationConsts.ACCOUNT_FIRST_NAME_MAX_LENGTH + 1);
        AccountUpdateSelfInfoDTO longFirstNameDto = new AccountUpdateSelfInfoDTO(version, longFirstName, "ValidLastName");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(longFirstNameDto)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_TOO_LONG));

        // 7. Too long lastName
        String longLastName = "L".repeat(ValidationConsts.ACCOUNT_LAST_NAME_MAX_LENGTH + 1);
        AccountUpdateSelfInfoDTO longLastNameDto = new AccountUpdateSelfInfoDTO(version, "ValidFirstName", longLastName);
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(longLastNameDto)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_TOO_LONG));
    }

    @Test
    void shouldReturnForbiddenWhenUpdatingSelfWithoutAuthCookie() {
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
                "NO_AUTH",
                "NO_AUTH"
        );

        RestAssured.given()
//                No authentication cookie
//                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(accountUpdateSelfInfoDTO)
                .patch(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldUpdateSelfAccountAndPersistChangesInDb() {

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
    void shouldReturnPreconditionFailedWhenSelfEtagDoesNotMatch() {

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
    void shouldReturnConflictWhenSelfVersionIsStale() {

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

    // Admin invoked update
    @Test
    void shouldReturnBadRequestWithSpecificValidationMessagesWhenUpdateAnyAccountValidationFails() {
        Response getResponse = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .accept(ContentType.JSON)
                .get(BASE_URI + "/" + candidate.getId())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String etag = getResponse.getHeader("ETag");
        Long version = getResponse.jsonPath().getLong("version");

        // 1. Empty body (both fields missing)
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body("{}")
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItems(
                        ValidationConsts.ACCOUNT_FIRST_NAME_BLANK,
                        ValidationConsts.ACCOUNT_LAST_NAME_BLANK
                ));

        // 2. Blank firstName
        AccountUpdateInfoDTO blankFirstName = new AccountUpdateInfoDTO(candidate.getId(), version, "   ", "ValidLastName");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(blankFirstName)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_BLANK));

        // 3. Blank lastName
        AccountUpdateInfoDTO blankLastName = new AccountUpdateInfoDTO(candidate.getId(), version, "ValidFirstName", "   ");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(blankLastName)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_BLANK));

        // 4. Too short firstName
        AccountUpdateInfoDTO shortFirstName = new AccountUpdateInfoDTO(candidate.getId(), version, "A", "ValidLastName");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(shortFirstName)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_TOO_SHORT));

        // 5. Too short lastName
        AccountUpdateInfoDTO shortLastName = new AccountUpdateInfoDTO(candidate.getId(), version, "ValidFirstName", "A");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(shortLastName)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_TOO_SHORT));

        // 6. Too long firstName
        String longFirstName = "F".repeat(ValidationConsts.ACCOUNT_FIRST_NAME_MAX_LENGTH + 1);
        AccountUpdateInfoDTO longFirstNameDto = new AccountUpdateInfoDTO(candidate.getId(), version, longFirstName, "ValidLastName");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(longFirstNameDto)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_TOO_LONG));

        // 7. Too long lastName
        String longLastName = "L".repeat(ValidationConsts.ACCOUNT_LAST_NAME_MAX_LENGTH + 1);
        AccountUpdateInfoDTO longLastNameDto = new AccountUpdateInfoDTO(candidate.getId(), version, "ValidFirstName", longLastName);
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(longLastNameDto)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_TOO_LONG));

        // 8. Version missing
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body("""
                          {
                            "id": "%s",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """.formatted(candidate.getId()))
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.PRECONDITION_FAILED.value())
                .body("message", Matchers.equalTo(I18n.PRECONDITION_FAILED_EXCEPTION));

        // 9. ID missing
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body("""
                          {
                            "version": "%s",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """.formatted(version))
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.PRECONDITION_FAILED.value())
                .body("message", Matchers.equalTo(I18n.PRECONDITION_FAILED_EXCEPTION));

        // 10. Invalid ID
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body("""
                          {
                            "id": "17",
                            "version": "%s",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """.formatted(version))
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldUpdateAnyAccountAndPersistChangesInDb() {
        Account account = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        Account createdUser = accountService.createAccountWithRoles(account, Set.of(RoleName.CANDIDATE));

        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO(
                createdUser.getId(),
                createdUser.getVersion(),
                "ADMIN_UPDATED_FIRST",
                "ADMIN_UPDATED_LAST"
        );

        ResponseBodyExtractionOptions response = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", updateInfoDTO.obtainEtag())
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract();

        Assertions.assertEquals("ADMIN_UPDATED_FIRST", response.jsonPath().getString("firstName"));
        Assertions.assertEquals("ADMIN_UPDATED_LAST", response.jsonPath().getString("lastName"));

        Account updatedAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        Assertions.assertEquals("ADMIN_UPDATED_FIRST", updatedAccount.getFirstName());
        Assertions.assertEquals("ADMIN_UPDATED_LAST", updatedAccount.getLastName());
    }

    @Test
    void shouldReturnUnauthorizedWhenUpdatingAnyAccountWithoutAuthCookie() {
        Account account = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        Account createdUser = accountService.createAccountWithRoles(account, Set.of(RoleName.CANDIDATE));

        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO(
                createdUser.getId(),
                createdUser.getVersion(),
                "NO_AUTH",
                "NO_AUTH"
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("If-Match", updateInfoDTO.obtainEtag())
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldReturnPreconditionFailedWhenAnyAccountEtagDoesNotMatch() {
        Account account = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        Account createdUser = accountService.createAccountWithRoles(account, Set.of(RoleName.CANDIDATE));

        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO(
                createdUser.getId(),
                createdUser.getVersion(),
                "ADMIN_UPDATED_FIRST",
                "ADMIN_UPDATED_LAST"
        );

        String invalidEtag = "invalid_etag_value";

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", invalidEtag)
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.PRECONDITION_FAILED.value());
    }

    @Test
    void shouldReturnConflictWhenAnyAccountVersionIsStale() {
        Account account = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        Account createdUser = accountService.createAccountWithRoles(account, Set.of(RoleName.CANDIDATE));

        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO(
                createdUser.getId(),
                createdUser.getVersion(),
                "ADMIN_UPDATED_FIRST",
                "ADMIN_UPDATED_LAST"
        );

        String etag = updateInfoDTO.obtainEtag();

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value());

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", etag)
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", containsString(I18n.OPTIMISTIC_LOCK_EXCEPTION));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonExistentAccount() {
        UUID nonExistentId = UUID.randomUUID();

        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO(
                nonExistentId,
                0L,
                "NON_EXISTENT",
                "NON_EXISTENT"
        );

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", updateInfoDTO.obtainEtag())
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

}
