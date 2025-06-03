package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;

import static org.assertj.core.api.Assertions.assertThat;

class JobOfferDeleteTest extends JobOfferIntegrationTestBase {

    @Test
    void shouldDeleteJobOfferTest() {
        JobOffer jobOffer = jobOfferList.getFirst();

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .delete(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.OK.value());

        assertThat(moopTestService.findAllJobOffers().size()).isEqualTo(2);
    }

    @Test
    void shouldNotDeleteJobOffer_UnauthorizedTest() {
        JobOffer jobOffer = jobOfferList.getFirst();

        RestAssured.given()
                .delete(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        assertThat(moopTestService.findAllJobOffers().size()).isEqualTo(3);
    }

    @Test
    void shouldNotDeleteJobOffer_ForbiddenTest() {
        JobOffer jobOffer = jobOfferList.getFirst();

        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .delete(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .delete(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        assertThat(moopTestService.findAllJobOffers().size()).isEqualTo(3);
    }

    @Test
    void shouldNotDeleteJobOffer_OfferPublishedTest() {
        JobOffer jobOffer = jobOfferList.get(1);

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .delete(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        assertThat(moopTestService.findAllJobOffers().size()).isEqualTo(3);
    }

    @Test
    void shouldNotDeleteJobOffer_OfferArchivedTest() {
        JobOffer jobOffer = jobOfferList.get(2);

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .delete(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        assertThat(moopTestService.findAllJobOffers().size()).isEqualTo(3);
    }


}
