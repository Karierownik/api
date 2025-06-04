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
                .get(BASE_URI)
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
                .get(BASE_URI + "?filter=" + "One")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });

        assertEquals(1, outputDTOList.size());
        assertEquals(domainList.get(0).getName(), outputDTOList.get(0).name());
        assertEquals(domainList.get(0).getDescription(), outputDTOList.get(0).description());
    }

    @Test
    void shouldNotFetchDomains_NotAuthorized() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldNotFetchDomains_Forbidden() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }
}

