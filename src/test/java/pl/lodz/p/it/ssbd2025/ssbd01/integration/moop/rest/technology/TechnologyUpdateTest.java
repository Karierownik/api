package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.technology;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.TechnologyMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TechnologyUpdateTest extends TechnologyIntegrationTestBase {

    @Test
    void shouldUpdateTechnology() {
        TechnologyOutputForUpdateDTO technology = TechnologyMapper.INSTANCE.toTechnologyOutputForUpdateDTO(technologyList.getFirst());

        TechnologyUpdateDTO technologyUpdateDTO = new TechnologyUpdateDTO(technology.id(), "nowaNazwa", "nowy prawidłowy opis", technology.version());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", technology.obtainEtag())
                .body(technologyUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value());

        assertEquals("nowaNazwa", moopTestService.findTechnologyById(technology.id()).getName());
    }

    @Test
    void shouldNotUpdateTechnology_Forbidden() {
        TechnologyOutputForUpdateDTO technology = TechnologyMapper.INSTANCE.toTechnologyOutputForUpdateDTO(technologyList.getFirst());

        TechnologyUpdateDTO technologyUpdateDTO = new TechnologyUpdateDTO(technology.id(), "nowaNazwa", "nowy prawidłowy opis", technology.version());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("If-Match", technology.obtainEtag())
                .body(technologyUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("If-Match", technology.obtainEtag())
                .body(technologyUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldNotUpdateTechnology_Unauthorized() {
        TechnologyOutputForUpdateDTO technology = TechnologyMapper.INSTANCE.toTechnologyOutputForUpdateDTO(technologyList.getFirst());

        TechnologyUpdateDTO technologyUpdateDTO = new TechnologyUpdateDTO(technology.id(), "nowaNazwa", "nowy prawidłowy opis", technology.version());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .header("If-Match", technology.obtainEtag())
                .body(technologyUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldNotUpdateTechnology_WithoutIfMatch() {
        TechnologyOutputForUpdateDTO technology = TechnologyMapper.INSTANCE.toTechnologyOutputForUpdateDTO(technologyList.getFirst());

        TechnologyUpdateDTO technologyUpdateDTO = new TechnologyUpdateDTO(technology.id(), "nowaNazwa", "nowy prawidłowy opis", technology.version());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(technologyUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotUpdateTechnology_PreconditionFailed() {
        TechnologyOutputForUpdateDTO technology = TechnologyMapper.INSTANCE.toTechnologyOutputForUpdateDTO(technologyList.getFirst());

        TechnologyUpdateDTO technologyUpdateDTO = new TechnologyUpdateDTO(technology.id(), "nowaNazwa", "nowy prawidłowy opis", technology.version());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", "invalid etag")
                .body(technologyUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.PRECONDITION_FAILED.value());
    }

    @Test
    void shouldNotUpdateTechnology_NameAlreadyExists() {
        TechnologyOutputForUpdateDTO technology = TechnologyMapper.INSTANCE.toTechnologyOutputForUpdateDTO(technologyList.getFirst());

        TechnologyUpdateDTO technologyUpdateDTO = new TechnologyUpdateDTO(technology.id(), technologyList.getLast().getName(), "nowy prawidłowy opis", technology.version());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", technology.obtainEtag())
                .body(technologyUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        assertEquals(technology.name(), moopTestService.findTechnologyById(technology.id()).getName());
    }

    @Test
    void shouldNotUpdateTechnology_VersionDoesNotMatch() {
        Technology technology = technologyList.getFirst();
        TechnologyOutputForUpdateDTO technologyDTO = new TechnologyOutputForUpdateDTO(technology.getId(), technology.getName(), technology.getDescription(), technology.getVersion() - 1);

        TechnologyUpdateDTO technologyUpdateDTO = new TechnologyUpdateDTO(technology.getId(), "nowaNazwa", "nowy prawidłowy opis", technologyDTO.version());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", technologyDTO.obtainEtag())
                .body(technologyUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        assertEquals(technology.getName(), moopTestService.findTechnologyById(technology.getId()).getName());
    }

    @ParameterizedTest
    @CsvSource({
            "'', description",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, description",
            "name, 'aaaaaaa'",
            "test-test, aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            "'',''",
            "'     ','description'",
            "name, '                         '"
    })
    void shouldNotUpdateTechnology_ValidationFailed(String name, String description) {
        TechnologyOutputForUpdateDTO technology = TechnologyMapper.INSTANCE.toTechnologyOutputForUpdateDTO(technologyList.getFirst());

        TechnologyUpdateDTO technologyUpdateDTO = new TechnologyUpdateDTO(technology.id(), name, description, technology.version());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", technology.obtainEtag())
                .body(technologyUpdateDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

    }
}
