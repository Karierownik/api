package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ResponseBodyExtractionOptions;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateWithRolesDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputSelfDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

class AccountCRUTest extends AccountIntegrationTestBase {

    @Test
    void shouldFindAllUsersTest() {
        ResponseBodyExtractionOptions body = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        assertFalse(body.as(List.class).isEmpty());
    }

    @Test
    void shouldFindSelfTest() {
        AccountOutputSelfDTO response = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .as(AccountOutputSelfDTO.class);

        Assertions.assertEquals(admin.getLogin(), response.login());
        Assertions.assertEquals(admin.getLastName(), response.lastName());
        Assertions.assertEquals(admin.isActive(), response.active());
        Assertions.assertEquals(admin.isVerified(), response.verified());
    }

    @Test
    void shouldCreateCandidateAccountTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, testEmail, testFirstName, testLastName);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        verify(mailService).sendAccountCreatedVerificationMail(eq(testEmail), any(Locale.class), any(String.class));
        Account testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
    }

    @Test
    void shouldNotCreateCandidateAccountWithExistingEmailTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(
                testLogin, testPassword, testEmail, testFirstName, testLastName
        );
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value());

        AccountCreateCandidateDTO duplicateEmailDTO = new AccountCreateCandidateDTO(
                "anotherLogin", "anotherPassword", testEmail, "AnotherFirstName", "AnotherLastName"
        );
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(duplicateEmailDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldNotCreateCandidateAccountWithExistingLoginTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(
                testLogin, testPassword, testEmail, testFirstName, testLastName
        );
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value());

        AccountCreateCandidateDTO duplicateLoginDTO = new AccountCreateCandidateDTO(
                testLogin, "anotherPassword", "anotherEmail@example.com", "AnotherFirstName", "AnotherLastName"
        );
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(duplicateLoginDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldCreateAccountWithRolesTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail, testFirstName, testLastName, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        verify(mailService).sendAccountCreatedInfoMail(eq(testEmail), any(Locale.class), any(String.class), any(String.class), any(String.class), any(String.class));
        Account testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
        assertTrue(roleNames.contains(RoleName.MODERATOR));
    }

    @Test
    void shouldUpdateAccountTest() {
        Account account = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        Account createdUser = accountService.createAccountWithRoles(account, Set.of(RoleName.CANDIDATE));

        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO(createdUser.getId(), 0L,"test", "test");

        ResponseBodyExtractionOptions updatedUserBody = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", updateInfoDTO.obtainEtag())
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract();

        Assertions.assertNotNull(updatedUserBody);
        Assertions.assertEquals(updateInfoDTO.lastName(), updatedUserBody.jsonPath().getString("lastName"));
    }


}