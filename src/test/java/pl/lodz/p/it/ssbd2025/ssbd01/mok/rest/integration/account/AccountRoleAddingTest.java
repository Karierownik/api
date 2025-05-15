package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AccountRoleAddingTest extends AccountIntegrationTestBase {

    @Test
    void shouldAddNewRoleToAccountTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + candidate.getId() + "/add-role")
                .then()
                .statusCode(HttpStatus.OK.value());


        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        List<RoleName> roleNames = updatedAccount.getRoles().stream()
                .map(Role::getRoleName)
                .toList();

        assertEquals(2, roleNames.size());
        assertTrue(roleNames.contains(RoleName.MODERATOR));
        assertTrue(roleNames.contains(RoleName.CANDIDATE));

        verify(mailService, times(1)).sendRoleAddToAccountMail(
                eq(candidate.getEmail()),
                eq(Locale.of(candidate.getLanguage())),
                eq(candidate.getLogin()),
                eq(RoleName.MODERATOR.toString())
        );
    }

    @Test
    void shouldNotAddRoleToAccount_roleAlreadyAssignedToAccountTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "CANDIDATE")
                .post(BASE_URI + "/" + candidate.getId() + "/add-role")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        assertEquals(1, updatedAccount.getRoles().size());
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldNotAddRoleToAccount_wrongRoleNameRequestTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "WRONG_ROLE")
                .post(BASE_URI + "/" + candidate.getId() + "/add-role")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        assertEquals(1, updatedAccount.getRoles().size());
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldNotAddRoleToAccount_unauthorizedAccountTest() {

        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + candidate.getId() + "/add-role")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        assertEquals(1, updatedAccount.getRoles().size());
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldNotAddRoleToAccount_accountNotFoundTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + UUID.randomUUID() + "/add-role")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        verifyNoInteractions(mailService);
    }

    @Test
    void shouldRemoveRoleFromAccountTest() {

        candidate.getRoles().add(testService.findByRoleName(RoleName.MODERATOR));
        candidate = testService.saveAndFlush(candidate);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + candidate.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.OK.value());


        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        List<RoleName> roleNames = updatedAccount.getRoles().stream()
                .map(Role::getRoleName)
                .toList();

        assertEquals(1, roleNames.size());
        assertFalse(roleNames.contains(RoleName.MODERATOR));
        assertTrue(roleNames.contains(RoleName.CANDIDATE));

        verify(mailService, times(1)).sendRoleRemoveFromAccountMail(
                eq(updatedAccount.getEmail()),
                eq(Locale.of(updatedAccount.getLanguage())),
                eq(updatedAccount.getLogin()),
                eq(RoleName.MODERATOR.toString())
        );
    }

    @Test
    void shouldNotRemoveRoleFromAccount_roleNotAssignedToAccountTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + candidate.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        assertEquals(1, updatedAccount.getRoles().size());
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldNotRemoveRoleFromAccount_lastRoleTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "CANDIDATE")
                .post(BASE_URI + "/" + candidate.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        assertEquals(1, updatedAccount.getRoles().size());
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldNotRemoveRoleFromAccount_wrongRoleNameRequestTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "WRONG_ROLE")
                .post(BASE_URI + "/" + candidate.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        assertEquals(1, updatedAccount.getRoles().size());
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldNotRemoveRoleFromAccount_unauthorizedAccountTest() {

        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "CANDIDATE")
                .post(BASE_URI + "/" + candidate.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        Account updatedAccount = testService.findByLogin(candidate.getLogin());
        assertEquals(1, updatedAccount.getRoles().size());
        verifyNoInteractions(mailService);
    }

    @Test
    void shouldNotRemoveRoleFromAccount_accountNotFoundTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "CANDIDATE")
                .post(BASE_URI + "/" + UUID.randomUUID() + "/remove-role")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        verifyNoInteractions(mailService);
    }
}
