package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.company;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanySignedOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.CompanyMapper;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CompanyFetchForUpdateTest extends CompanyIntegrationTestBase {

    @Test
    void shouldFetchCompanyForUpdate() {
        Response getResponse =
                RestAssured.given()
                        .contentType(ContentType.JSON)
                        .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                        .get(BASE_URI + "/" + companyList.getFirst().getId())
                        .then()
                        .statusCode(HttpStatus.OK.value())
                        .extract()
                        .response();

        assertThat(getResponse.header("ETag").replace("\"", "")).isEqualTo(CompanyMapper.INSTANCE.toCompanySignedOutputDTO(companyList.getFirst()).obtainEtag());
        assertEquals(getResponse.body().as(CompanySignedOutputDTO.class).name(), companyList.getFirst().getName());
        assertEquals(getResponse.body().as(CompanySignedOutputDTO.class).email(), companyList.getFirst().getEmail());
    }

    @Test
    void shouldNotFetchCompanyForUpdate_Unauthorized() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .get(BASE_URI + "/" + companyList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldNotFetchCompanyForUpdate_Forbidden() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/" + companyList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .get(BASE_URI + "/" + companyList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldNotFetchCompanyForUpdate_NotFound() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "/" + UUID.randomUUID())
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }
}
