package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.jobApplication;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferApplicationOutputDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JobApplicationFindTest extends JobApplicationIntegrationTestBase {

    @Test
    void shouldFindJobApplication() {
        List<JobOfferApplicationOutputDTO> outputDTOs = RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<>() {
                });

        assertEquals(candidate.getId(), outputDTOs.getFirst().accountID());
        assertEquals(jobOfferList.getFirst().getId(), outputDTOs.getFirst().jobOfferID());
        assertEquals("cvPath", outputDTOs.getFirst().cvFilePath());
        assertEquals("email@email.com", outputDTOs.getFirst().emailToSendTo());
    }

    @Test
    void shouldNotFindJobApplication_Forbidden() {
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldNotFindJobApplication_Unauthorized() {
        RestAssured.given()
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

}
