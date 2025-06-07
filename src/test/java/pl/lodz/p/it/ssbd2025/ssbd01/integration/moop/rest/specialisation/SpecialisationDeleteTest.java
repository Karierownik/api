package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.specialisation;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpecialisationDeleteTest extends SpecialisationIntegrationTestBase {

    @Test
    void shouldDeleteSpecialisation() {
        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .delete(BASE_URI + "/" + specialisationList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.OK.value());

        assertEquals(specialisationList.size() - 1, moopTestService.findAllSpecialisations().size());
    }

    @Test
    void shouldNotDeleteSpecialisation_JobOffersWithSpecialisationExists() {
        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .delete(BASE_URI + "/" + specialisationList.getLast().getId())
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        assertEquals(specialisationList.size(), moopTestService.findAllSpecialisations().size());
    }

    @Test
    void shouldNotDeleteSpecialisation_Unauthorized() {
        RestAssured.given()
                .contentType("application/json")
                .delete(BASE_URI + "/" + specialisationList.getLast().getId())
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        assertEquals(specialisationList.size(), moopTestService.findAllSpecialisations().size());
    }

    @Test
    void shouldNotDeleteSpecialisation_Forbidden() {
        RestAssured.given()
                .contentType("application/json")
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .delete(BASE_URI + "/" + specialisationList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .contentType("application/json")
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .delete(BASE_URI + "/" + specialisationList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        assertEquals(specialisationList.size(), moopTestService.findAllSpecialisations().size());
    }
}
