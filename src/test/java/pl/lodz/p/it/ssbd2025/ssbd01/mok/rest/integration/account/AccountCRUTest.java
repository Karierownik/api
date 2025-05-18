package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ResponseBodyExtractionOptions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateWithRolesDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputSelfDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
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
    void shouldNotFindAllUsers_UnauthorizedTest() {
        RestAssured.given()
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldNotFindAllUsers_ForbiddenTest() {
        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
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
    void shouldNotFindSelf_UnauthorizedTest() {
        RestAssured.given()
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldCreateCandidateAccountTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, testEmail, testFirstName, testLastName, testLocation);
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
                testLogin, testPassword, testEmail, testFirstName, testLastName, testLocation
        );
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value());

        AccountCreateCandidateDTO duplicateEmailDTO = new AccountCreateCandidateDTO(
                "anotherLogin", "anotherPassword", testEmail, "AnotherFirstName", "AnotherLastName", "AnotherLocation"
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
                testLogin, testPassword, testEmail, testFirstName, testLastName, testLocation
        );
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value());

        AccountCreateCandidateDTO duplicateLoginDTO = new AccountCreateCandidateDTO(
                testLogin, "anotherPassword", "anotherEmail@example.com", "AnotherFirstName", "AnotherLastName", "AnotherLocation"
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
    void shouldNotCreateAccountWithRoles_NotAuthorizedTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail, testFirstName, testLastName, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value())
                .body("message", Matchers.containsString(I18n.ACCESS_DENIED_EXCEPTION));

        Optional<Account> account = accountService.findByLogin(testLogin);
        assertThrows(AccountNotFoundException.class, () -> account.orElseThrow(AccountNotFoundException::new));
    }

    @Test
    void shouldNotCreateAccountWithRoles_LoginAlreadyExistsTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateWithRolesDTO accountCreateWithRolesDTO1 = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail, testFirstName, testLastName, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO1)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        String testEmail2 = "test2@email.com";
        AccountCreateWithRolesDTO accountCreateWithRolesDTO2 = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail2, testFirstName, testLastName, roles);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO2)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", Matchers.containsString(I18n.LOGIN_ALREADY_EXISTS_EXCEPTION));
    }

    @Test
    void shouldNotCreateAccountWithRoles_EmailAlreadyExistsTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateWithRolesDTO accountCreateWithRolesDTO1 = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail, testFirstName, testLastName, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO1)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        String testLogin2 = "kartofel";
        AccountCreateWithRolesDTO accountCreateWithRolesDTO2 = new AccountCreateWithRolesDTO(testLogin2, testPassword, testEmail, testFirstName, testLastName, roles);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO2)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", Matchers.containsString(I18n.EMAIL_ALREADY_EXISTS_EXCEPTION));
    }

    @Test
    void shouldNotCreateAccountWithRoles_PasswordIsBlankTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(testLogin, "       ", testEmail, testFirstName, testLastName, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_PASSWORD_BLANK));
    }

    @Test
    void shouldNotCreateAccountWithRoles_RoleNamesIsNullTest() {
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail, testFirstName, testLastName, null);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ROLE_NAMES_IS_NULL));
    }

    @Test
    void shouldNotCreateAccountWithRoles_RoleNamesAreEmptyTest() {
        Set<RoleName> roles = new HashSet<>();
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail, testFirstName, testLastName, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ROLE_NAMES_IS_EMPTY));
    }

    @Test
    void shouldNotCreateAccountWithRoles_EmailInvalidFormatTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(testLogin, testPassword, "invalidEmail", testFirstName, testLastName, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_INVALID_FORMAT));
    }

    @Test
    void shouldNotCreateAccountWithRoles_FirstNameTooShortTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail, "a", testLastName, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_TOO_SHORT));
    }

    @Test
    void shouldNotCreateAccountWithRoles_LastNameTooLongTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail, testFirstName, "a".repeat(101), roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_TOO_LONG));
    }

    @Test
    void shouldNotCreateCandidateAccount_BlankLoginTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(" ", testPassword, testEmail, testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LOGIN_BLANK));
    }

    @Test
    void shouldNotCreateCandidateAccount_LoginTooShortTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO("a", testPassword, testEmail, testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LOGIN_TOO_SHORT));
    }

    @Test
    void shouldNotCreateCandidateAccount_LoginToLongTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO("a".repeat(101), testPassword, testEmail, testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LOGIN_TOO_LONG));
    }

    @Test
    void shouldNotCreateCandidateAccount_BlankPasswordTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, " ", testEmail, testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_PASSWORD_BLANK));
    }

    @Test
    void shouldNotCreateCandidateAccount_PasswordTooShortTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, "a", testEmail, testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_PASSWORD_TOO_SHORT));
    }

    @Test
    void shouldNotCreateCandidateAccount_PasswordTooLongTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, "a".repeat(101), testEmail, testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_PASSWORD_TOO_LONG));
    }

    @Test
    void shouldNotCreateCandidateAccount_BlankEmailTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, " ", testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_BLANK));
    }

    @Test
    void shouldNotCreateCandidateAccount_EmailInvalidFormatTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, "invalidEmail", testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_INVALID_FORMAT));
    }

    @Test
    void shouldNotCreateCandidateAccount_EmailMissingAtSymbolTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, "userexample.com", testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_INVALID_FORMAT));
    }

    @Test
    void shouldNotCreateCandidateAccount_EmailMissingDomainNameTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, "user@.com", testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_INVALID_FORMAT));
    }

    @Test
    void shouldNotCreateCandidateAccount_EmailMissingUsernameTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, "@example.com", testFirstName, testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_INVALID_FORMAT));
    }

    @Test
    void shouldNotCreateCandidateAccount_BlankFirstNameTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, testEmail, " ", testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_BLANK));
    }

    @Test
    void shouldNotCreateCandidateAccount_FirstNameTooShortTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, testEmail, "a", testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_TOO_SHORT));
    }

    @Test
    void shouldNotCreateCandidateAccount_FirstNameTooLongTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, testEmail, "a".repeat(101), testLastName, testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_TOO_LONG));
    }

    @Test
    void shouldNotCreateCandidateAccount_BlankLastNameTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, testEmail, testFirstName, " ", testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_BLANK));
    }

    @Test
    void shouldNotCreateCandidateAccount_LastNameTooShortTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, testEmail, testFirstName, "a", testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_TOO_SHORT));
    }

    @Test
    void shouldNotCreateCandidateAccount_LastNameTooLongTest() {
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(testLogin, testPassword, testEmail, testFirstName, "a".repeat(101), testLocation);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_TOO_LONG));
    }

    @Test
    void shouldNotCreateCandidateAccount_MissingLoginTest() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body("""
                          {
                            "password": "ValidPassword",
                            "email": "ValidEmail@example.com",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """
                )
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LOGIN_BLANK));
    }

    @Test
    void shouldNotCreateCandidateAccount_MissingPasswordTest() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body("""
                          {
                            "login": "ValidLogin",
                            "email": "ValidEmail@example.com",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """
                )
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_PASSWORD_BLANK));
    }

    @Test
    void shouldNotCreateCandidateAccount_MissingEmailTest() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body("""
                          {
                            "login": "ValidLogin",
                            "password": "ValidPassword",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """
                )
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_EMAIL_BLANK));
    }

    @Test
    void shouldNotCreateCandidateAccount_MissingFirstNameTest() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body("""
                          {
                            "login": "ValidLogin",
                            "password": "ValidPassword",
                            "email": "ValidEmail@example.com",
                            "lastName": "ValidLastName"
                          }
                        """
                )
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_FIRST_NAME_BLANK));
    }

    @Test
    void shouldNotCreateCandidateAccount_MissingLastNameTest() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body("""
                          {
                            "login": "ValidLogin",
                            "password": "ValidPassword",
                            "email": "ValidEmail@example.com",
                            "firstName": "ValidFirstName"
                          }
                        """
                )
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LAST_NAME_BLANK));
    }
}