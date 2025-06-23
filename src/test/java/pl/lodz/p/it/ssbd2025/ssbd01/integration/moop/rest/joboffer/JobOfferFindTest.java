package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTOWithLinks;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferDetailsOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobOfferMapper;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JobOfferFindTest extends JobOfferIntegrationTestBase {

    @Test
    void shouldFindJobOfferTest() {
        JobOffer jobOffer = jobOfferList.getFirst();

        JobOfferDetailsOutputDTO foundJobOfferDTO = RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract().body().as(JobOfferDetailsOutputDTO.class);

        assertThat(foundJobOfferDTO).isNotNull();
        assertEquals(foundJobOfferDTO.id(), jobOffer.getId());
        assertEquals(foundJobOfferDTO.title(), jobOffer.getTitle());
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
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "/" + UUID.randomUUID())
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body("message", Matchers.equalTo(I18n.JOB_OFFER_NOT_FOUND_EXCEPTION));
    }

    @Test
    void shouldNotFindJobOfferTest_Forbidden() {
        JobOffer jobOffer = jobOfferList.getFirst();
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .get(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldFindPublishedJobOfferTest() {
        JobOffer jobOffer = jobOfferList.getFirst();

        JobOfferDetailsOutputDTO foundJobOfferDTO = RestAssured.given()
                .get(BASE_URI + "/published/" + jobOffer.getId())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract().body().as(JobOfferDetailsOutputDTO.class);

        assertThat(foundJobOfferDTO).isNotNull();
        assertEquals(foundJobOfferDTO.id(), jobOffer.getId());
        assertEquals(foundJobOfferDTO.title(), jobOffer.getTitle());
        assertEquals(foundJobOfferDTO.content(), jobOffer.getContent());
        assertEquals(foundJobOfferDTO.locationName(), jobOffer.getLocation().getName());
        assertEquals(foundJobOfferDTO.workMode(), jobOffer.getWorkMode().name());
        assertEquals(foundJobOfferDTO.originUrl(), jobOffer.getOriginUrl());
        assertEquals(foundJobOfferDTO.employmentType(), jobOffer.getEmploymentType().name());
        assertEquals(foundJobOfferDTO.expertiseArea(), jobOffer.getExpertiseArea());
    }

    @Test
    void shouldNotFindPublishedJobOfferTest() {
        RestAssured.given()
                .get(BASE_URI + "/published/" + UUID.randomUUID())
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body("message", Matchers.equalTo(I18n.JOB_OFFER_NOT_FOUND_EXCEPTION));
    }

    @Test
    void shouldNotFindPublishedJobOfferTest_OfferIsPending() {
        RestAssured.given()
                .get(BASE_URI + "/published/" + jobOfferList.getLast().getId())
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body("message", Matchers.equalTo(I18n.JOB_OFFER_NOT_FOUND_EXCEPTION));
    }

    @Test
    void shouldFindJobOffersByStatusTest() {
        PageDTOWithLinks<JobOfferOutputDTO> response = RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI + "?filter=state==PENDING")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<>() {
                });

        assertThat(response.content())
                .isNotNull()
                .hasSize(1)
                .usingRecursiveFieldByFieldElementComparatorIgnoringFields(
                        "createdAt",
                        "modifiedAt",
                        "technologies.createdAt",
                        "technologies.modifiedAt"
                )
                .contains(JobOfferMapper.INSTANCE.toJobOfferOutputDto(jobOfferList.getLast()));

    }

    @Test
    void shouldNotFindJobOffersByStatusTest_Unauthorized() {
        RestAssured.given()
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

    }

    @Test
    void shouldNotFindJobOffersByStatusTest_Forbidden() {
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }
}
