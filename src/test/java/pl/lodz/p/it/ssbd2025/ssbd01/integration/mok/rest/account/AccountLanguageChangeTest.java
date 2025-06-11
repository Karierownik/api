package pl.lodz.p.it.ssbd2025.ssbd01.integration.mok.rest.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateLanguageDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.ACCOUNT_LANGUAGE_BLANK;
import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.ACCOUNT_LANGUAGE_LENGTH;

class AccountLanguageChangeTest extends AccountIntegrationTestBase {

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

    private static Stream<Arguments> invalidArguments() {
        return Stream.of(
                Arguments.of(new AccountUpdateLanguageDTO("polish"), ACCOUNT_LANGUAGE_LENGTH),
                Arguments.of(new AccountUpdateLanguageDTO("p"), ACCOUNT_LANGUAGE_LENGTH),
                Arguments.of(new AccountUpdateLanguageDTO("       "), ACCOUNT_LANGUAGE_BLANK)
        );
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("invalidArguments")
    void shouldNotChangeLanguage_InvalidLanguage(AccountUpdateLanguageDTO accountUpdateLanguageDTO, String expectedErrorMessage) {
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(accountUpdateLanguageDTO)
                .post(BASE_URI + "/self/language")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("invalidParams.reason", Matchers.hasItem(expectedErrorMessage));
    }

}
