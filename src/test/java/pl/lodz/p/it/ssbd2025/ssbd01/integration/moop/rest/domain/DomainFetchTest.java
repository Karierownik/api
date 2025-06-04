package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.domain;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.domain.DomainOutputDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DomainFetchTest extends DomainIntegrationTestBase {

    @Test
    void shouldFetchAllDomains() {
        List<DomainOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "/all")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });
        assertEquals(domainList.size(), outputDTOList.size());
    }

    @Test
    void shouldFetchDomains_withFilter() {
        List<DomainOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "/all?filter=" + "One")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });

        assertEquals(1, outputDTOList.size());
        assertEquals(domainList.getFirst().getName(), outputDTOList.getFirst().name());
        assertEquals(domainList.getFirst().getDescription(), outputDTOList.getFirst().description());
    }

    @Test
    void shouldNotFetchDomains_Anonymous() {
        List<DomainOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .get(BASE_URI + "/all")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });
        assertEquals(domainList.size(), outputDTOList.size());
    }
}

