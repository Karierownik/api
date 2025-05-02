package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ResponseBodyExtractionOptions;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateBasicDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateWithRolesDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.mail.host=localhost",
        "spring.mail.port=3025",
        "spring.mail.protocol=smtp",
        "spring.mail.username=",  // clear auth
        "spring.mail.password="
})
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
        AccountOutputDTO response = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .as(AccountOutputDTO.class);

        Assertions.assertEquals(admin.getLogin(), response.getLogin());
        Assertions.assertEquals(admin.getLastName(), response.getLastName());
        Assertions.assertEquals(admin.isActive(), response.isActive());
        Assertions.assertEquals(admin.isVerified(), response.isVerified());
    }

    @Test
    void shouldCreateBasicAccountTest() {
        AccountCreateBasicDTO accountCreateBasicDTO = new AccountCreateBasicDTO(testLogin, testPassword, testEmail, testFirstName, testLastName);

        String createdUserUrl = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("Accept-Language", "en")
                .body(accountCreateBasicDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        Assertions.assertNotNull(createdUserUrl);

        Account testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
    }

    @Test
    void shouldCreateAccountWithRolesTest() {
        Set<RoleName> roles = new HashSet<>(Arrays.asList(RoleName.MODERATOR, RoleName.CANDIDATE));
        AccountCreateBasicDTO accountCreateWithRolesDTO = new AccountCreateWithRolesDTO(testLogin, testPassword, testEmail, testFirstName, testLastName, roles);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(accountCreateWithRolesDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        Account testAccount = accountService.findByLogin(testLogin).orElseThrow(AccountNotFoundException::new);
        List<RoleName> roleNames = testAccount.getRoles().stream().map(Role::getRoleName).toList();

        assertTrue(roleNames.contains(RoleName.CANDIDATE));
        assertTrue(roleNames.contains(RoleName.MODERATOR));
    }

    @Test
    void shouldUpdateAccountTest() {
        Account account = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        Account createdUser = accountService.create(account, Set.of(RoleName.CANDIDATE));

        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO();
        updateInfoDTO.setId(createdUser.getId());
        updateInfoDTO.setLastName("updatedLastName");

        ResponseBodyExtractionOptions updatedUserBody = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract();

        Assertions.assertNotNull(updatedUserBody);
        Assertions.assertEquals(updateInfoDTO.getLastName(), updatedUserBody.jsonPath().getString("lastName"));
    }


}