package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.jobApplication;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.jobofferapplication.JobOfferShortApplicationOutputDTO;

import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class JobApplicationDidApplyFindTest extends JobApplicationIntegrationTestBase {

    @Test
    void shouldFindJobApplication_didApplyFind() {
        JobOfferShortApplicationOutputDTO outputDTO = RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/" + jobOfferList.getFirst().getId().toString())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<>() {
                });

        assertEquals(true, outputDTO.applied());
        assertTrue(jobApplication.getCreatedAt().truncatedTo(ChronoUnit.SECONDS)
                .isEqual(outputDTO.createdAt().truncatedTo(ChronoUnit.SECONDS)));
    }

    @Test
    void shouldFindJobApplication_didNotApplyFind() {
        JobOfferShortApplicationOutputDTO outputDTO = RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/" + jobOfferList.getLast().getId().toString())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<>() {
                });

        assertEquals(false, outputDTO.applied());
        assertNull(outputDTO.createdAt());
    }

    @Test
    void shouldFindJobApplication_Forbidden() {
        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "/" + jobOfferList.getLast().getId().toString())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldNotFindJobApplication_Unauthorized() {
        RestAssured.given()
                .get(BASE_URI + "/" + jobOfferList.getLast().getId().toString())
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }
}
