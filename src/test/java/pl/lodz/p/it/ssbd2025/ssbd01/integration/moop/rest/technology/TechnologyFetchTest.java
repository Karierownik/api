package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.technology;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;


class TechnologyFetchTest extends TechnologyIntegrationTestBase {

    @Test
    void shouldFetchAllTechnologies() {
        List<TechnologyOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });

        assertEquals(technologyList.size(), outputDTOList.size());
    }

    @Test
    void shouldFetchTechnologies_withFilter() {
        List<TechnologyOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "?filter=" + "name=ilike=mongo")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<List<TechnologyOutputDTO>>() {
                });

        assertEquals(1, outputDTOList.size());
    }

}
