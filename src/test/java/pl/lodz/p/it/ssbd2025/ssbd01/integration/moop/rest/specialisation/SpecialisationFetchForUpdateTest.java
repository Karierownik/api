package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.specialisation;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.SpecialisationMapper;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SpecialisationFetchForUpdateTest extends SpecialisationIntegrationTestBase {

    @Test
    void shouldFetchSpecialisationForUpdate() {
        Response getResponse =
                RestAssured.given()
                        .contentType(ContentType.JSON)
                        .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                        .get(BASE_URI + "/" + specialisationList.getFirst().getId())
                        .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .response();

        assertThat(getResponse.header("ETag").replace("\"", ""))
                .isEqualTo(SpecialisationMapper.INSTANCE.toSpecialisationOutputForUpdateDTO(specialisationList.getFirst()).obtainEtag());
        assertEquals(getResponse.body().as(SpecialisationOutputForUpdateDTO.class).name(), specialisationList.getFirst().getName());
    }

    @Test
    void shouldNotFetchSpecialisationForUpdate_Unauthorized() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .get(BASE_URI + "/" + specialisationList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldNotFetchSpecialisationForUpdate_Forbidden() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/" + specialisationList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .get(BASE_URI + "/" + specialisationList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldNotFetchSpecialisationForUpdate_NotFound() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "/" + UUID.randomUUID())
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }
}