package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferDetailsOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JobOfferFindTest extends JobOfferIntegrationTestBase {

    @Test
    void shouldFindJobOfferTest() {
        JobOffer jobOffer = jobOfferList.getFirst();

        JobOfferDetailsOutputDTO foundJobOfferDTO = RestAssured.given()
                .get(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract().body().as(JobOfferDetailsOutputDTO.class);

        assertThat(foundJobOfferDTO).isNotNull();
        assertEquals(foundJobOfferDTO.id(), jobOffer.getId());
        assertEquals(foundJobOfferDTO.title(), jobOffer.getTitle());
        assertEquals(foundJobOfferDTO.companyName(), jobOffer.getCompanyName());
        assertEquals(foundJobOfferDTO.content(), jobOffer.getContent());
        assertEquals(foundJobOfferDTO.locationName(), jobOffer.getLocation().getName());
        assertEquals(foundJobOfferDTO.workMode(), jobOffer.getWorkMode().name());
        assertEquals(foundJobOfferDTO.originUrl(), jobOffer.getOriginUrl());
        assertEquals(foundJobOfferDTO.employmentType(), jobOffer.getEmploymentType().name());
        assertEquals(foundJobOfferDTO.expertiseArea(), jobOffer.getExpertiseArea());
    }

    @Test
    void shouldNotFindJobOfferTest() {
        RestAssured.given()
                .get(BASE_URI + "/" + UUID.randomUUID())
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body("message", Matchers.equalTo(I18n.JOB_OFFER_NOT_FOUND_EXCEPTION));
    }
}
