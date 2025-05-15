package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateLanguageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountLanguageChangeTest extends AccountIntegrationTestBase {

    @Test
    void shouldChangeLanguageTest() {
        String newLanguage = "en";
        AccountUpdateLanguageDTO accountUpdateLanguageDTO = new AccountUpdateLanguageDTO(newLanguage);

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountUpdateLanguageDTO)
                .post(BASE_URI + "/self/language")
                .then()
                .statusCode(HttpStatus.OK.value());

        Account updatedUser = testService.findByLogin(admin.getLogin());
        assertEquals(newLanguage, updatedUser.getLanguage());
    }

    @Test
    void shouldNotChangeLanguage_languageToLongTest() {

        AccountUpdateLanguageDTO languageDTO = new AccountUpdateLanguageDTO("polish");

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(languageDTO)
                .post(BASE_URI + "/self/language")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LANGUAGE_LENGTH));
    }

    @Test
    void shouldNotChangeLanguage_languageToShortTest() {

        AccountUpdateLanguageDTO languageDTO = new AccountUpdateLanguageDTO("p");

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(languageDTO)
                .post(BASE_URI + "/self/language")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LANGUAGE_LENGTH));
    }

    @Test
    void shouldNotChangeLanguage_languageBlankTest() {

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body("{}")
                .post(BASE_URI + "/self/language")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LANGUAGE_BLANK));
    }
}
