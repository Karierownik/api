package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.technology;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;

import static org.junit.jupiter.api.Assertions.*;

class TechnologyCreateTest extends TechnologyIntegrationTestBase {

    @Test
    void shouldCreateTechnology() {
        String technologyName = "JavaScript";
        String description = "Garbage Shit";
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO(technologyName, description);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        assertNotNull(moopTestService.findTechnologyByName(technologyName));
    }

    @Test
    void shouldNotCreateTechnology_EmptyName() {
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO("", "Description");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        assertTrue(moopTestService.findTechnologyByName(technologyCreateDTO.name()).isEmpty());
    }

    @Test
    void shouldNotCreateTechnology_IdenticalNameAlreadyExists() {
        String technologyName = technologyList.getFirst().getName();
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO(technologyName, "Description");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        assertEquals(1, moopTestService.findAllTechnologies().stream().filter(t -> t.getName().equals(technologyName)).count());
    }

    @Test
    void shouldNotCreateTechnology_SimilarNameAlreadyExists() {
        String technologyName = "mongodb";
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO(technologyName, "Description");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        assertEquals(0, moopTestService.findAllTechnologies().stream().filter(t -> t.getName().equals(technologyName)).count());
    }

    @Test
    void shouldNotCreateTechnology_Unauthorized() {
        String technologyName = "anything";
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO(technologyName, "Description");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        assertTrue(moopTestService.findTechnologyByName(technologyName).isEmpty());
    }

    @Test
    void shouldNotCreateTechnology_NullNameTest() {
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO(null, "Description");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotCreateTechnology_NameTooLongTest() {
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO("a".repeat(51), "Description");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotCreateTechnology_EmptyDescriptionTest() {
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO("Technology", "");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotCreateTechnology_DescriptionTooLongTest() {
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO("Technology", "a".repeat(401));

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotCreateTechnology_DescriptionTooShortTest() {
        TechnologyCreateDTO technologyCreateDTO = new TechnologyCreateDTO("Technology", "a".repeat(9));

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }
}
