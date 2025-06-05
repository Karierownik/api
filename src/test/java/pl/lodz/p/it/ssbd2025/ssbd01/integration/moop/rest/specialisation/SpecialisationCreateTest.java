package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.specialisation;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SpecialisationCreateTest extends SpecialisationIntegrationTestBase {

    @Test
    void shouldCreateSpecialisation() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "Description for New Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        Specialisation createdSpecialisation = moopTestService.findSpecialisationByName(createDTO.name());
        assertEquals(createDTO.name(), createdSpecialisation.getName());
        assertEquals(createDTO.description(), createdSpecialisation.getDescription());
        assertEquals(createDTO.domainId(), createdSpecialisation.getDomain().getId());
    }

    @Test
    void shouldNotCreateSpecialisation_SpecialisationAlreadyExists() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                specialisationList.getFirst().getName(),
                "Description for Existing Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldNotCreateSpecialisation_InvalidDomain() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "Description for New Specialisation",
                UUID.randomUUID()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    void shouldNotCreateSpecialisation_EmptyName() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "",
                "Description for New Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotCreateSpecialisation_EmptyDescription() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "",
                domainList.getLast().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotCreateSpecialisation_Unauthorized() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "Description for New Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldNotCreateSpecialisation_UnauthorizedWithoutCookie() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "Description for New Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }
}
