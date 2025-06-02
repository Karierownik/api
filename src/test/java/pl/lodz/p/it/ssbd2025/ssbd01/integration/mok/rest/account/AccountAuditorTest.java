package pl.lodz.p.it.ssbd2025.ssbd01.integration.mok.rest.account;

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

class AccountAuditorTest extends AccountIntegrationTestBase {

    @Test
    void shouldSetCreateByModifiedByTest() {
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

        Account testAccount = testService.findByLogin(TEST_LOGIN);
        assertEquals(admin.getId(), testAccount.getCreatedBy().getId());
        assertNotNull(testAccount.getCreatedAt());
        assertEquals(admin.getId(), testAccount.getModifiedBy().getId());
        assertNotNull(testAccount.getModifiedAt());
    }

    @Test
    void shouldSetModifiedByTest() {
        Account account = new Account(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, "EN");
        Account createdUser = testService.createAccountWithRoles(account, Set.of(RoleName.CANDIDATE));

        Account testAccount = testService.findByLogin(TEST_LOGIN);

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

        testAccount = testService.findByLogin(TEST_LOGIN);

        assertNull(testAccount.getCreatedBy());
        assertNotNull(testAccount.getCreatedAt());
        assertEquals(admin.getId(), testAccount.getModifiedBy().getId());
        assertNotEquals(testAccount.getModifiedAt(), testAccount.getCreatedAt());
    }
}
