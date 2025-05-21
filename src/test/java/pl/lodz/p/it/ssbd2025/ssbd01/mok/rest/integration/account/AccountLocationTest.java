package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountLocationTest extends AccountIntegrationTestBase {

    @ParameterizedTest
    @CsvSource({
            "'mrówka', 'Mrówka', 'LocationValid'",
            "'ząb zupa zębowa', 'Ząb Zupa Zębowa', 'Location with many words'",
            "'bielsko-biała', 'Bielsko-Biała', 'Location with dash'",
            "'AAAAA', 'Aaaaa', 'Location with upper case'",
            "'aaaa-bbbb cccc', 'Aaaa-Bbbb Cccc', 'Location with dash and many words'",
    })
    void shouldCreateCandidateAccount_LocationValidTest(String inputLocation, String expectedLocation, String description) {
        System.out.println("Test description: " + description);
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(
                testLogin,
                testPassword,
                testEmail,
                testFirstName,
                testLastName,
                inputLocation
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value());

        Account testAccount = testService.findAccountWithLocationByLogin(testLogin);
        assertEquals(expectedLocation, testAccount.getLocation().getName());
    }

    @ParameterizedTest
    @CsvSource({
            "'aa', 'Location too short'",
            "'a'.repeat(101), 'Location too long'",
            "'InvalidLocation123', 'Invalid format with numbers'",
            "'aaaa  aaaa', 'Too many spaces'",
            "'aaaa@aaaa', 'Special characters not allowed'",
            "'aaaa- aaaa', 'Space after dash'",
            "'aaaa -aaaa', 'Space before dash'",
            "' aaaa', 'Space before location'",
            "'aaaa ', 'Space after location'",
            "'aaaa-', 'Dash at the end'",
            "'-aaaa', 'Dash at the beginning'"
    })
    void shouldNotCreateCandidateAccount_InvalidLocationTest(String location, String description) {
        System.out.println("Test description: " + description);
        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(
                testLogin,
                testPassword,
                testEmail,
                testFirstName,
                testLastName,
                location
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", Matchers.hasItem(ValidationConsts.ACCOUNT_LOCATION_INVALID_FORMAT));
    }

    @Test
    void shouldNotCreateCandidateAccount_LocationMissingTest() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body("""
                          {
                            "login": "ValidLogin",
                            "password": "ValidPassword",
                            "email": "ValidEmail@example.com",
                            "firstName": "ValidFirstName",
                            "lastName": "ValidLastName"
                          }
                        """
                )
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value());
    }
}
