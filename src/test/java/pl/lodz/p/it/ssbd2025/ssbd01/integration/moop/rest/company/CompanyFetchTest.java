package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.company;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyOutputDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompanyFetchTest extends CompanyIntegrationTestBase {

    @Test
    void shouldFetchAllCompanies() {
        List<CompanyOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });

        assertEquals(companyList.size(), outputDTOList.size());
    }

    @Test
    void shouldFetchCompanies_withFilter() {
        List<CompanyOutputDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "?filter=" + "CrUeL")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });

        assertEquals(1, outputDTOList.size());
    }
}
