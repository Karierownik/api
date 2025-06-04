package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.specialisation;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SpecialisationFetchTest extends SpecialisationIntegrationTestBase {
    @Test
    void shouldFetchAllSpecialisation() {
        List<SpecialisationOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "/all")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });
        assertEquals(specialisationList.size(), outputDTOList.size());
    }

    @Test
    void shouldFetchSpecialisations_withFilter() {
        List<SpecialisationOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "/all?filter=" + "One")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });

        assertEquals(1, outputDTOList.size());
        assertEquals(specialisationList.getFirst().getName(), outputDTOList.getFirst().name());
        assertEquals(specialisationList.getFirst().getDescription(), outputDTOList.getFirst().description());
        assertEquals(specialisationList.getFirst().getDomain().getName(), outputDTOList.getFirst().domain().name());
        assertEquals(specialisationList.getFirst().getDomain().getDescription(), outputDTOList.getFirst().domain().description());
    }

    @Test
    void shouldNotFetchSpecialisations_Anonymous() {
        List<SpecialisationOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .get(BASE_URI + "/all")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });
        assertEquals(specialisationList.size(), outputDTOList.size());
    }
}

