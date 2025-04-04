package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ResponseBodyExtractionOptions;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;

import java.util.List;
import java.util.UUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccountControllerTest extends PostgresContainer {

    private static final String BASE_URI = "/api/accounts";

    @LocalServerPort
    private int port;

    @BeforeEach
    void setupRestAssured() {
        RestAssured.port = port;
    }

    @Test
    void getAllUsersTest() {
        ResponseBodyExtractionOptions body = RestAssured.given()
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        Assertions.assertFalse(body.as(List.class).isEmpty());
    }

    @Test
    void registerTest() {
        AccountCreateDTO accountCreateDTO = new AccountCreateDTO();
        accountCreateDTO.setLogin("registerTestLogin");
        accountCreateDTO.setPassword("registerTestPassword");
        accountCreateDTO.setEmail("registerTest@Email.com");
        accountCreateDTO.setFirstName("registerTestFirstName");
        accountCreateDTO.setLastName("registerTestLastName");

        String createdUserUrl = RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateDTO)
                .post(BASE_URI + "/candidate")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        Assertions.assertNotNull(createdUserUrl);

        ResponseBodyExtractionOptions body = RestAssured.given()
                .get(createdUserUrl)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        Assertions.assertEquals(accountCreateDTO.getLogin(), body.jsonPath().getString("login"));
    }

    @Test
    void createAccountTest() {
        AccountCreateDTO accountCreateDTO = new AccountCreateDTO();
        accountCreateDTO.setLogin("createTestLogin");
        accountCreateDTO.setPassword("createTestPassword");
        accountCreateDTO.setEmail("createTest@Email.com");
        accountCreateDTO.setFirstName("createTestFirstName");
        accountCreateDTO.setLastName("createTestLastName");

        String createdUserUrl = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(accountCreateDTO)
                .post(BASE_URI + "?roleName=ADMIN")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        Assertions.assertNotNull(createdUserUrl);

        ResponseBodyExtractionOptions body = RestAssured.given()
                .get(createdUserUrl)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        Assertions.assertEquals(accountCreateDTO.getLogin(), body.jsonPath().getString("login"));
    }

    @Test
    void updateAccountTest() {
        AccountCreateDTO accountCreateDTO = new AccountCreateDTO();
        accountCreateDTO.setLogin("updateTestLogin");
        accountCreateDTO.setPassword("updateTestPassword");
        accountCreateDTO.setEmail("updateTest@Email.com");
        accountCreateDTO.setFirstName("updateTestFirstName");
        accountCreateDTO.setLastName("updateTestLastName");

        String createdUserUrl = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(accountCreateDTO)
                .post(BASE_URI + "?roleName=ADMIN")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        Assertions.assertNotNull(createdUserUrl);

        ResponseBodyExtractionOptions body = RestAssured.given()
                .get(createdUserUrl)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        Assertions.assertEquals(accountCreateDTO.getLogin(), body.jsonPath().getString("login"));

        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO();
        updateInfoDTO.setId(UUID.fromString(body.jsonPath().getString("id")));
        updateInfoDTO.setFirstName("updatedLastName");
        updateInfoDTO.setLastName("updatedLastName");

        ResponseBodyExtractionOptions updatedUserBody = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract();

        Assertions.assertNotNull(updatedUserBody);
        Assertions.assertEquals(updateInfoDTO.getFirstName(), updatedUserBody.jsonPath().getString("firstName"));
    }

}