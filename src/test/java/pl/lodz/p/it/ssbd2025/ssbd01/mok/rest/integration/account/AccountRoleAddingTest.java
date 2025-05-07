package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AccountRoleAddingTest extends AccountIntegrationTestBase {

    @Test
    void shouldAddNewRoleToAccountTest() {

        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount = accountService.createAccountWithRoles(testAccount, Set.of(RoleName.CANDIDATE));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + testAccount.getId() + "/add-role")
                .then()
                .statusCode(HttpStatus.OK.value());

        testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
        assertTrue(roleNames.contains(RoleName.MODERATOR));

        verify(mailService, times(1)).sendAccountCreatedInfoMail(
                eq(testAccount.getEmail()),
                eq(Locale.of(testAccount.getLanguage())),
                eq(testAccount.getLogin()),
                any(),
                eq(testAccount.getFirstName()),
                eq(testAccount.getLastName())
        );

        verify(mailService, times(1)).sendRoleAddToAccountMail(
                eq(testAccount.getEmail()),
                eq(Locale.of(testAccount.getLanguage())),
                eq(testAccount.getLogin()),
                eq(RoleName.MODERATOR.toString())
        );
    }

    @Test
    void shouldNotAddExistingRoleToAccountTest() {

        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount = accountService.createAccountWithRoles(testAccount, Set.of(RoleName.CANDIDATE));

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

        verify(mailService, times(1)).sendAccountCreatedInfoMail(
                eq(testAccount.getEmail()),
                eq(Locale.of(testAccount.getLanguage())),
                eq(testAccount.getLogin()),
                any(),
                eq(testAccount.getFirstName()),
                eq(testAccount.getLastName())
        );
    }

    @Test
    void shouldRemoveRoleFromAccountTest() {

        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount = accountService.createAccountWithRoles(testAccount, Set.of(RoleName.CANDIDATE, RoleName.MODERATOR));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + testAccount.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.OK.value());


        testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertFalse(roleNames.contains(RoleName.MODERATOR));
        assertTrue(roleNames.contains(RoleName.CANDIDATE));

        verify(mailService, times(1)).sendAccountCreatedInfoMail(
                eq(testAccount.getEmail()),
                eq(Locale.of(testAccount.getLanguage())),
                eq(testAccount.getLogin()),
                any(),
                eq(testAccount.getFirstName()),
                eq(testAccount.getLastName())
        );

        verify(mailService, times(1)).sendRoleRemoveFromAccountMail(
                eq(testAccount.getEmail()),
                eq(Locale.of(testAccount.getLanguage())),
                eq(testAccount.getLogin()),
                eq(RoleName.MODERATOR.toString())
        );
    }

    @Test
    void shouldNotRemoveNonExistingRoleFromAccountTest() {

        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount = accountService.createAccountWithRoles(testAccount, Set.of(RoleName.CANDIDATE));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + testAccount.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();
        assertTrue(roleNames.contains(RoleName.CANDIDATE));

        verify(mailService, times(1)).sendAccountCreatedInfoMail(
                eq(testAccount.getEmail()),
                eq(Locale.of(testAccount.getLanguage())),
                eq(testAccount.getLogin()),
                any(),
                eq(testAccount.getFirstName()),
                eq(testAccount.getLastName())
        );
    }

    @Test
    void shouldNotRemoveLastRoleTest() {

        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount = accountService.createAccountWithRoles(testAccount, Set.of(RoleName.CANDIDATE));

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "CANDIDATE")
                .post(BASE_URI + "/" + testAccount.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();
        assertTrue(roleNames.contains(RoleName.CANDIDATE));

        verify(mailService, times(1)).sendAccountCreatedInfoMail(
                eq(testAccount.getEmail()),
                eq(Locale.of(testAccount.getLanguage())),
                eq(testAccount.getLogin()),
                any(),
                eq(testAccount.getFirstName()),
                eq(testAccount.getLastName())
        );
    }
}
