package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.technology;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TechnologyDeleteTest extends TechnologyIntegrationTestBase {

    @Test
    void shouldDeleteTechnology() {
        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .delete(BASE_URI + "/" + technologyList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.OK.value());

        assertEquals(technologyList.size() - 1, moopTestService.findAllTechnologies().size());
    }

    @Test
    void shouldNotDeleteTechnology_JobOffersWithTechnologyExists() {
        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .delete(BASE_URI + "/" + technologyList.getLast().getId())
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        assertEquals(technologyList.size(), moopTestService.findAllTechnologies().size());
    }

    @Test
    void shouldNotDeleteTechnology_Unauthorized() {
        RestAssured.given()
                .contentType("application/json")
                .delete(BASE_URI + "/" + technologyList.getLast().getId())
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        assertEquals(technologyList.size(), moopTestService.findAllTechnologies().size());
    }

    @Test
    void shouldNotDeleteTechnology_Forbidden() {
        RestAssured.given()
                .contentType("application/json")
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .delete(BASE_URI + "/" + technologyList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .contentType("application/json")
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .delete(BASE_URI + "/" + technologyList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        assertEquals(technologyList.size(), moopTestService.findAllTechnologies().size());
    }
}
