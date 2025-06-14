package pl.lodz.p.it.ssbd2025.ssbd01.integration.mok.rest.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ResponseBodyExtractionOptions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateWithRolesDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputSelfDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.*;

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

    private static Stream<Arguments> createAccountWWithRolesInvalidArguments() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        return Stream.of(
                Arguments.of(ACCOUNT_PASSWORD_BLANK, new AccountCreateWithRolesDTO(TEST_LOGIN, "       ", TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, roles)),
                Arguments.of(ROLE_NAMES_IS_EMPTY, new AccountCreateWithRolesDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, null)),
                Arguments.of(ROLE_NAMES_IS_EMPTY, new AccountCreateWithRolesDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, new HashSet<RoleName>())),
                Arguments.of(ACCOUNT_EMAIL_INVALID_FORMAT, new AccountCreateWithRolesDTO(TEST_LOGIN, TEST_PASSWORD, "invalidEmail", TEST_FIRST_NAME, TEST_LAST_NAME, roles)),
                Arguments.of(ACCOUNT_FIRST_NAME_TOO_SHORT, new AccountCreateWithRolesDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, "a", TEST_LAST_NAME, roles)),
                Arguments.of(ACCOUNT_LAST_NAME_TOO_LONG, new AccountCreateWithRolesDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, "a".repeat(101), roles))
        );
    }

    private static Stream<Arguments> createCandidateInvalidArguments() {
        return Stream.of(
                Arguments.of(ACCOUNT_LOGIN_BLANK, new AccountCreateCandidateDTO(" ", TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_LOGIN_TOO_SHORT, new AccountCreateCandidateDTO("a", TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_LOGIN_TOO_LONG, new AccountCreateCandidateDTO("a".repeat(101), TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_PASSWORD_BLANK, new AccountCreateCandidateDTO(TEST_LOGIN, " ", TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_PASSWORD_TOO_SHORT, new AccountCreateCandidateDTO(TEST_LOGIN, "a", TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_PASSWORD_TOO_LONG, new AccountCreateCandidateDTO(TEST_LOGIN, "a".repeat(101), TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_EMAIL_BLANK, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, " ", TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_EMAIL_INVALID_FORMAT, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, "invalidEmail", TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_EMAIL_INVALID_FORMAT, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, "userexample.com", TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_EMAIL_INVALID_FORMAT, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, "user@.com", TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_EMAIL_INVALID_FORMAT, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, "@example.com", TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_FIRST_NAME_BLANK, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, " ", TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_FIRST_NAME_TOO_SHORT, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, "a", TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_FIRST_NAME_TOO_LONG, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, "a".repeat(101), TEST_LAST_NAME, TEST_LOCATION)),
                Arguments.of(ACCOUNT_LAST_NAME_BLANK, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, " ", TEST_LOCATION)),
                Arguments.of(ACCOUNT_LAST_NAME_TOO_SHORT, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, "a", TEST_LOCATION)),
                Arguments.of(ACCOUNT_LAST_NAME_TOO_LONG, new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, "a".repeat(101), TEST_LOCATION))
        );
    }

    private static Stream<Arguments> missingArguments() {
        return Stream.of(
                Arguments.of("""
                          {
                            "password": "ValidPassword",
                            "email": "ValidEmail@example.com",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """, ACCOUNT_LOGIN_BLANK),
                Arguments.of("""
                          {
                            "login": "ValidLogin",
                            "email": "ValidEmail@example.com",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """, ACCOUNT_PASSWORD_BLANK),
                Arguments.of("""
                          {
                            "login": "ValidLogin",
                            "password": "ValidPassword",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """, ACCOUNT_EMAIL_BLANK),
                Arguments.of("""
                          {
                            "login": "ValidLogin",
                            "password": "ValidPassword",
                            "email": "ValidEmail@example.com",
                            "lastName": "ValidLastName"
                          }
                        """, ACCOUNT_FIRST_NAME_BLANK),
                Arguments.of("""
                          {
                            "login": "ValidLogin",
                            "password": "ValidPassword",
                            "email": "ValidEmail@example.com",
                            "firstName": "ValidFirstName"
                          }
                        """, ACCOUNT_LAST_NAME_BLANK)
        );
    }

    @Test
    void shouldCreateCandidateAccountTest() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        verify(mailService).sendAccountCreatedVerificationMail(eq(TEST_EMAIL), any(Locale.class), any(String.class));
        Account testAccount = testService.findByLogin(TEST_LOGIN);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
    }

    @Test
    void shouldNotCreateCandidateAccountWithExistingEmailTest() {
        AccountCreateCandidateDTO duplicateEmailDTO = new AccountCreateCandidateDTO(
                "anotherLogin", "anotherPassword", admin.getEmail(), "AnotherFirstName", "AnotherLastName", "AnotherLocation"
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
        AccountCreateCandidateDTO duplicateLoginDTO = new AccountCreateCandidateDTO(
                admin.getLogin(), "anotherPassword", "anotherEmail@example.com", "AnotherFirstName", "AnotherLastName", "AnotherLocation"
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
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        verify(mailService).sendAccountCreatedInfoMail(eq(TEST_EMAIL), any(Locale.class), any(String.class), any(String.class), any(String.class), any(String.class));
        Account testAccount = testService.findByLogin(TEST_LOGIN);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
        assertTrue(roleNames.contains(RoleName.MODERATOR));
    }

    @Test
    void shouldNotCreateAccountWithRoles_NotAuthorizedTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateWithRolesDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value())
                .body("message", Matchers.containsString(I18n.ACCESS_DENIED_EXCEPTION));

        assertThrows(AccountNotFoundException.class, () -> testService.findByLogin(TEST_LOGIN));
    }

    @Test
    void shouldNotCreateAccountWithRoles_LoginAlreadyExistsTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));

        AccountCreateWithRolesDTO accountCreateWithRolesDTO2 = new AccountCreateWithRolesDTO("admin", TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, roles);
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

        AccountCreateWithRolesDTO accountCreateWithRolesDTO2 = new AccountCreateWithRolesDTO(TEST_LOGIN, TEST_PASSWORD, "admin@gmail.com", TEST_FIRST_NAME, TEST_LAST_NAME, roles);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO2)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value())
                .body("message", Matchers.containsString(I18n.EMAIL_ALREADY_EXISTS_EXCEPTION));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("createAccountWWithRolesInvalidArguments")
    void shouldNotCreateAccountWithRoles_InvalidArguments(String expectedMessage, AccountCreateWithRolesDTO accountCreateWithRolesDTO) {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("invalidParams.reason", Matchers.hasItem(expectedMessage));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("createCandidateInvalidArguments")
    void shouldNotCreateCandidateAccount_InvalidArguments(String expectedMessage, AccountCreateCandidateDTO accountCreateCandidateDTO) {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("invalidParams.reason", Matchers.hasItem(expectedMessage));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("missingArguments")
    void shouldNotCreateCandidateAccount_MissingArguments(String body, String expectedMessage) {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(body)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("invalidParams.reason", Matchers.hasItem(expectedMessage));
    }


}