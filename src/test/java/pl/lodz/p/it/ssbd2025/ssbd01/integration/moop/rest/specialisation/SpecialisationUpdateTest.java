package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.specialisation;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationDomainOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.SpecialisationMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class SpecialisationUpdateTest extends SpecialisationIntegrationTestBase {

    @Test
    void shouldUpdateSpecialisation() {
        Specialisation specialisation = specialisationList.getLast();
        UUID newDomainUUID = specialisationList.getFirst().getDomain().getId();

        assertNotEquals(specialisation.getDomain().getId(), newDomainUUID, "New domain should be different from the current one");

        SpecialisationOutputForUpdateDTO specialisationOutputDTO = SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisation);

        SpecialisationUpdateDTO specialisationUpdateDTO = new SpecialisationUpdateDTO(
                specialisationOutputDTO.id(),
                "Nowa Nazwa Specjalizacji",
                "Nowy poprawny opis specjalizacji",
//                specialisationOutputDTO.domain().id(),
                newDomainUUID,
                specialisationOutputDTO.version()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", specialisationOutputDTO.obtainEtag())
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value());

        Specialisation updatedSpecialisation = moopTestService.findSpecialisationById(specialisationOutputDTO.id());
        assertEquals("Nowa Nazwa Specjalizacji", updatedSpecialisation.getName());
        assertEquals("Nowy poprawny opis specjalizacji", updatedSpecialisation.getDescription());
        assertEquals(newDomainUUID, updatedSpecialisation.getDomain().getId());
    }

    @Test
    void shouldNotUpdateSpecialisation_Forbidden() {
        Specialisation specialisation = specialisationList.getFirst();
        SpecialisationOutputForUpdateDTO specialisationOutputDTO = SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisation);

        SpecialisationUpdateDTO specialisationUpdateDTO = new SpecialisationUpdateDTO(
                specialisationOutputDTO.id(),
                "Nowa Nazwa Specjalizacji",
                "Nowy poprawny opis specjalizacji",
                specialisationOutputDTO.domain().id(),
                specialisationOutputDTO.version()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("If-Match", specialisationOutputDTO.obtainEtag())
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("If-Match", specialisationOutputDTO.obtainEtag())
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        Specialisation notUpdatedSpecialisation = moopTestService.findSpecialisationById(specialisationOutputDTO.id());
        assertEquals(specialisation.getName(), notUpdatedSpecialisation.getName());
    }

    @Test
    void shouldNotUpdateSpecialisation_Unauthorized() {
        Specialisation specialisation = specialisationList.getFirst();
        SpecialisationOutputForUpdateDTO specialisationOutputDTO = SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisation);

        SpecialisationUpdateDTO specialisationUpdateDTO = new SpecialisationUpdateDTO(
                specialisationOutputDTO.id(),
                "Nowa Nazwa Specjalizacji",
                "Nowy poprawny opis specjalizacji",
                specialisationOutputDTO.domain().id(),
                specialisationOutputDTO.version()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("If-Match", specialisationOutputDTO.obtainEtag())
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        Specialisation notUpdatedSpecialisation = moopTestService.findSpecialisationById(specialisationOutputDTO.id());
        assertEquals(specialisation.getName(), notUpdatedSpecialisation.getName());
    }

    @Test
    void shouldNotUpdateSpecialisation_WithoutIfMatch() {
        Specialisation specialisation = specialisationList.getFirst();
        SpecialisationOutputForUpdateDTO specialisationOutputDTO = SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisation);

        SpecialisationUpdateDTO specialisationUpdateDTO = new SpecialisationUpdateDTO(
                specialisationOutputDTO.id(),
                "Nowa Nazwa Specjalizacji",
                "Nowy poprawny opis specjalizacji",
                specialisationOutputDTO.domain().id(),
                specialisationOutputDTO.version()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        Specialisation notUpdatedSpecialisation = moopTestService.findSpecialisationById(specialisationOutputDTO.id());
        assertEquals(specialisation.getName(), notUpdatedSpecialisation.getName());
    }

    @Test
    void shouldNotUpdateSpecialisation_PreconditionFailed() {
        Specialisation specialisation = specialisationList.getFirst();
        SpecialisationOutputForUpdateDTO specialisationOutputDTO = SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisation);

        SpecialisationUpdateDTO specialisationUpdateDTO = new SpecialisationUpdateDTO(
                specialisationOutputDTO.id(),
                "Nowa Nazwa Specjalizacji",
                "Nowy poprawny opis specjalizacji",
                specialisationOutputDTO.domain().id(),
                specialisationOutputDTO.version()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", "invalid_etag")
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.PRECONDITION_FAILED.value());

        Specialisation notUpdatedSpecialisation = moopTestService.findSpecialisationById(specialisationOutputDTO.id());
        assertEquals(specialisation.getName(), notUpdatedSpecialisation.getName());
    }

    @Test
    void shouldNotUpdateSpecialisation_NameAlreadyExists() {
        Specialisation specialisationToUpdate = specialisationList.getFirst();
        Specialisation existingSpecialisation = specialisationList.getLast();
        assertNotEquals(specialisationToUpdate.getId(), existingSpecialisation.getId());

        SpecialisationOutputForUpdateDTO specialisationOutputDTO = SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisationToUpdate);

        SpecialisationUpdateDTO specialisationUpdateDTO = new SpecialisationUpdateDTO(
                specialisationOutputDTO.id(),
                existingSpecialisation.getName(), // Existing name
                "Nowy poprawny opis specjalizacji",
                specialisationOutputDTO.domain().id(),
                specialisationOutputDTO.version()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", specialisationOutputDTO.obtainEtag())
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        Specialisation notUpdatedSpecialisation = moopTestService.findSpecialisationById(specialisationOutputDTO.id());
        assertEquals(specialisationToUpdate.getName(), notUpdatedSpecialisation.getName());
    }

    @Test
    void shouldNotUpdateSpecialisation_VersionDoesNotMatch() {
        Specialisation specialisation = specialisationList.getFirst();

        SpecialisationOutputForUpdateDTO specialisationOutputDTO = new SpecialisationOutputForUpdateDTO(
                specialisation.getId(),
                specialisation.getName(),
                specialisation.getDescription(),
                new SpecialisationDomainOutputDTO(specialisation.getDomain().getId(),
                        specialisation.getDomain().getName(), specialisation.getDomain().getDescription()),
                specialisation.getVersion() - 1
        );


        SpecialisationUpdateDTO specialisationUpdateDTO = new SpecialisationUpdateDTO(
                specialisationOutputDTO.id(),
                "Nowa Nazwa Specjalizacji",
                "Nowy poprawny opis specjalizacji",
                specialisationOutputDTO.domain().id(),
                specialisationOutputDTO.version()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", specialisationOutputDTO.obtainEtag())
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        Specialisation notUpdatedSpecialisation = moopTestService.findSpecialisationById(specialisationOutputDTO.id());
        assertEquals(specialisation.getName(), notUpdatedSpecialisation.getName());
    }

    @Test
    void shouldNotUpdateSpecialisation_InvalidDomain() {
        Specialisation specialisation = specialisationList.getFirst();
        SpecialisationOutputForUpdateDTO specialisationOutputDTO = SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisation);

        SpecialisationUpdateDTO specialisationUpdateDTO = new SpecialisationUpdateDTO(
                specialisationOutputDTO.id(),
                "Nowa Nazwa Specjalizacji",
                "Nowy poprawny opis specjalizacji",
                UUID.randomUUID(), // Non-existent domain ID
                specialisationOutputDTO.version()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", specialisationOutputDTO.obtainEtag())
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        Specialisation notUpdatedSpecialisation = moopTestService.findSpecialisationById(specialisationOutputDTO.id());
        assertEquals(specialisation.getName(), notUpdatedSpecialisation.getName());
    }

    @ParameterizedTest
    @CsvSource({
            "'', description",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, description", // > 80 chars
            "name, ''",
            "name, aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", // > 500 chars
            "'',''",
            "'     ','description'",
            "name, '                         '"
    })
    void shouldNotUpdateSpecialisation_ValidationFailed(String name, String description) {
        Specialisation specialisation = specialisationList.getFirst();
        SpecialisationOutputForUpdateDTO specialisationOutputDTO = SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisation);

        SpecialisationUpdateDTO specialisationUpdateDTO = new SpecialisationUpdateDTO(
                specialisationOutputDTO.id(),
                name,
                description,
                specialisationOutputDTO.domain().id(),
                specialisationOutputDTO.version()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", specialisationOutputDTO.obtainEtag())
                .body(specialisationUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        Specialisation notUpdatedSpecialisation = moopTestService.findSpecialisationById(specialisationOutputDTO.id());
        assertEquals(specialisation.getName(), notUpdatedSpecialisation.getName());
        assertEquals(specialisation.getDescription(), notUpdatedSpecialisation.getDescription());
    }
}