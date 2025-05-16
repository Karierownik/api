package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateWithRolesDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class AccountAuditorTest extends AccountIntegrationTestBase {

    @Test
    void shouldSetCreateByModifiedByTest() {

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

        Account testAccount = testService.findByLogin(testLogin);
        assertEquals(admin.getId(), testAccount.getCreatedBy().getId());
        assertNotNull(testAccount.getCreatedAt());
        assertEquals(admin.getId(), testAccount.getModifiedBy().getId());
        assertNotNull(testAccount.getModifiedAt());
    }

    @Test
    void shouldSetModifiedByTest() {
        Account account = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        Account createdUser = testService.createAccountWithRoles(account, Set.of(RoleName.CANDIDATE));

        Account testAccount = testService.findByLogin(testLogin);

        assertNull(testAccount.getCreatedBy());
        assertNotNull(testAccount.getCreatedAt());
        assertNull(testAccount.getModifiedBy());
        assertNotNull(testAccount.getModifiedAt());


        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO(createdUser.getId(), 0L,"test", "test");

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .header("If-Match", updateInfoDTO.obtainEtag())
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract();

        testAccount = testService.findByLogin(testLogin);

        assertNull(testAccount.getCreatedBy());
        assertNotNull(testAccount.getCreatedAt());
        assertEquals(admin.getId(), testAccount.getModifiedBy().getId());
        assertFalse(testAccount.getModifiedAt().equals(testAccount.getCreatedAt()));
    }
}
