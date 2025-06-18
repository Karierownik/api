package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferDetailsOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferUpdateDTO;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JobOfferUpdateTest extends JobOfferIntegrationTestBase {


    @Test
    void shouldUpdateJobOffer() {
        String newTitle = "aaa";
        JobOfferUpdateDTO updateDTO = new JobOfferUpdateDTO(jobOfferList.getFirst().getId(), 0L , newTitle,
                null, null,
                null, null, null, null, null, null, null, null);

        String ifMatch = updateDTO.obtainEtag();

        JobOfferDetailsOutputDTO jobOfferDetailsOutputDTO = RestAssured.given()
                .header(HttpHeaders.IF_MATCH, ifMatch)
                .contentType(ContentType.JSON).body(updateDTO).cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .patch(BASE_URI).then().statusCode(HttpStatus.OK.value())
                .extract().body().as(JobOfferDetailsOutputDTO.class);

        assertEquals(newTitle, jobOfferDetailsOutputDTO.title());

    }

    @Test
    void shouldNotUpdateJobOffer_Forbidden() {
        String newTitle = "aaa";
        JobOfferUpdateDTO updateDTO = new JobOfferUpdateDTO(jobOfferList.getFirst().getId(), 0L, newTitle,
                null, null,
                null, null, null, null, null, null, null, null);

        String ifMatch = updateDTO.obtainEtag();
         RestAssured.given()
                .contentType(ContentType.JSON).header(HttpHeaders.IF_MATCH, ifMatch).body(updateDTO).cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .patch(BASE_URI).then().statusCode(HttpStatus.FORBIDDEN.value());

    }

    @Test
    void shouldNotUpdateJobOffer_BadRequest() {
        String newTitle = "a";
        JobOfferUpdateDTO updateDTO = new JobOfferUpdateDTO(jobOfferList.getFirst().getId(), 0L, newTitle,
                null, null,
                null, null, null, null, null, null, null, null);

        String ifMatch = updateDTO.obtainEtag();
        RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.IF_MATCH, ifMatch)
                .body(updateDTO).cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .patch(BASE_URI).then().statusCode(HttpStatus.BAD_REQUEST.value());
    }
}
