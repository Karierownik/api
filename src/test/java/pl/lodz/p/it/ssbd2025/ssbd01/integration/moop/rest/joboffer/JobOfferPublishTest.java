package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferState;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JobOfferPublishTest extends JobOfferIntegrationTestBase {

    Map<UUID, Integer> getTechnologyCountsMap(Set<Technology> technologies) {
        var techIds = technologies.stream()
                .map(AbstractEntity::getId)
                .toList();

        return techIds.stream()
                .collect(Collectors.toMap(
                        id -> id,
                        id -> moopTestService.findTechnologyById(id).getJobOfferCount()
                ));
    }

    @Test
    void shouldPublishJobOffer() {
        JobOffer jobOffer = jobOfferList.getFirst();
        jobOffer.setState(JobOfferState.PENDING);
        moopTestService.saveAndFlush(jobOffer);

        Map<UUID, Integer> countsBefore = getTechnologyCountsMap(jobOffer.getTechnologies());

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + jobOffer.getId() + "/publish")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        JobOffer publishedJobOffer = moopTestService.findJobOfferById(jobOffer.getId());
        assertEquals(JobOfferState.PUBLISHED, publishedJobOffer.getState());


        for (Technology technology : publishedJobOffer.getTechnologies()) {
            assertEquals(countsBefore.get(technology.getId()) + 1, technology.getJobOfferCount());
        }
    }

    @Test
    void shouldPublishJobOffer_AlreadyPublishedException() {
        JobOffer jobOffer = jobOfferList.getFirst();
        jobOffer.setState(JobOfferState.PENDING);
        moopTestService.saveAndFlush(jobOffer);

        Map<UUID, Integer> countsBefore = getTechnologyCountsMap(jobOffer.getTechnologies());

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + jobOffer.getId() + "/publish")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        LocalDateTime ogDate = moopTestService.findJobOfferById(jobOffer.getId()).getModifiedAt().truncatedTo(ChronoUnit.MILLIS);

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + jobOffer.getId() + "/publish")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        JobOffer publishedJobOffer = moopTestService.findJobOfferById(jobOffer.getId());
        assertEquals(JobOfferState.PUBLISHED, publishedJobOffer.getState());
        for (Technology technology : publishedJobOffer.getTechnologies()) {
            assertEquals(countsBefore.get(technology.getId()) + 1, technology.getJobOfferCount());
        }
        assertThat(publishedJobOffer.getModifiedAt().truncatedTo(ChronoUnit.MILLIS)).isEqualTo(ogDate);
    }

    @Test
    void shouldNotPublishJobOffer_NoTechnologies() {
        JobOffer jobOffer = jobOfferList.getFirst();
        jobOffer.setTechnologies(Set.of());
        jobOffer.setState(JobOfferState.PENDING);
        moopTestService.saveAndFlush(jobOffer);

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + jobOffer.getId() + "/publish")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldNotPublishJobOffer_Forbidden() {
        JobOffer jobOffer = jobOfferList.getFirst();
        jobOffer.setState(JobOfferState.PENDING);
        moopTestService.saveAndFlush(jobOffer);

        Map<UUID, Integer> countsBefore = getTechnologyCountsMap(jobOffer.getTechnologies());

        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .post(BASE_URI + "/" + jobOffer.getId() + "/publish")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        JobOffer publishedJobOffer = moopTestService.findJobOfferById(jobOffer.getId());
        assertEquals(JobOfferState.PENDING, publishedJobOffer.getState());
        for (Technology technology : publishedJobOffer.getTechnologies()) {
            assertEquals(countsBefore.get(technology.getId()), technology.getJobOfferCount());
        }
    }

    @Test
    void shouldNotPublishJobOffer_Unauthorized() {
        JobOffer jobOffer = jobOfferList.getFirst();
        jobOffer.setState(JobOfferState.PENDING);
        moopTestService.saveAndFlush(jobOffer);

        Map<UUID, Integer> countsBefore = getTechnologyCountsMap(jobOffer.getTechnologies());

        RestAssured.given()
                .post(BASE_URI + "/" + jobOffer.getId() + "/publish")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        JobOffer publishedJobOffer = moopTestService.findJobOfferById(jobOffer.getId());
        assertEquals(JobOfferState.PENDING, publishedJobOffer.getState());
        for (Technology technology : publishedJobOffer.getTechnologies()) {
            assertEquals(countsBefore.get(technology.getId()), technology.getJobOfferCount());
        }
    }

    @Test
    void shouldNotPublishJobOffer_InvalidState() {
        JobOffer jobOffer = jobOfferList.getFirst();
        jobOffer.setState(JobOfferState.ARCHIVED);
        moopTestService.saveAndFlush(jobOffer);

        Map<UUID, Integer> countsBefore = getTechnologyCountsMap(jobOffer.getTechnologies());

        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + jobOffer.getId() + "/publish")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        JobOffer publishedJobOffer = moopTestService.findJobOfferById(jobOffer.getId());
        assertEquals(JobOfferState.ARCHIVED, publishedJobOffer.getState());
        for (Technology technology : publishedJobOffer.getTechnologies()) {
            assertEquals(countsBefore.get(technology.getId()), technology.getJobOfferCount());
        }
    }


}
