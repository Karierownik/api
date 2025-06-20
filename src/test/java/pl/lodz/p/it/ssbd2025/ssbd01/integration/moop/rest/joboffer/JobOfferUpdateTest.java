package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferDetailsOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JobOfferUpdateTest extends JobOfferIntegrationTestBase {


    @Test
    void shouldUpdateTitle() {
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
    void shouldUpdateTechnologies_ReplaceTechnologies() {
        Set<UUID> newTechnologies = Set.of(technologyList.get(1).getId());
        int removedTechnologyJobCount = technologyList.getFirst().getJobOfferCount();
        int newTechnologyJobCount = technologyList.get(1).getJobOfferCount();
        JobOfferUpdateDTO updateDTO = new JobOfferUpdateDTO(jobOfferList.getFirst().getId(), 0L , null,
                null, null,
                null, null, null, null, null, null, newTechnologies, null);

        String ifMatch = updateDTO.obtainEtag();

        JobOfferDetailsOutputDTO jobOfferDetailsOutputDTO = RestAssured.given()
                .header(HttpHeaders.IF_MATCH, ifMatch)
                .contentType(ContentType.JSON).body(updateDTO).cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .patch(BASE_URI).then().statusCode(HttpStatus.OK.value())
                .extract().body().as(JobOfferDetailsOutputDTO.class);

        assertEquals(1, jobOfferDetailsOutputDTO.technologies().size());
        Technology addedTechnology = moopTestService.findTechnologyById(technologyList.get(1).getId());
        assertEquals(newTechnologyJobCount + 1, addedTechnology.getJobOfferCount());
        assertEquals(addedTechnology.getId(), jobOfferDetailsOutputDTO.technologies().iterator().next().id());
        Technology removedTechnology = moopTestService.findTechnologyById(technologyList.getFirst().getId());
        assertEquals(removedTechnologyJobCount - 1, removedTechnology.getJobOfferCount());
    }

    @Test
    void shouldUpdateTechnologies_retainTechnology() {
        int retainedTechnologyJobCount = 1;
        technologyList.get(1).setJobOfferCount(retainedTechnologyJobCount);
        jobOfferList.getFirst().getTechnologies().add(technologyList.get(1));
        moopTestService.saveAndFlush(jobOfferList.getFirst());
        moopTestService.saveAndFlush(technologyList.get(1));
        Technology retainedTechnology = moopTestService.findTechnologyById(technologyList.get(1).getId());
        assertEquals(retainedTechnologyJobCount, retainedTechnology.getJobOfferCount());
        int removedTechnologyJobCount = technologyList.getFirst().getJobOfferCount();
        int newTechnologyJobCount = technologyList.get(2).getJobOfferCount();

        assertEquals(1, retainedTechnology.getJobOfferCount());
        Set<UUID> updatedTechnologies = Set.of(technologyList.get(1).getId(), technologyList.get(2).getId());
        assertEquals(1, technologyList.getFirst().getJobOfferCount());
        assertEquals(0, technologyList.get(2).getJobOfferCount());
        JobOfferUpdateDTO updateDTO = new JobOfferUpdateDTO(jobOfferList.getFirst().getId(), 1L , null,
                null, null,
                null, null, null, null, null, null, updatedTechnologies, null);

        String ifMatch = updateDTO.obtainEtag();

        JobOfferDetailsOutputDTO jobOfferDetailsOutputDTO = RestAssured.given()
                .header(HttpHeaders.IF_MATCH, ifMatch)
                .contentType(ContentType.JSON).body(updateDTO).cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .patch(BASE_URI).then().statusCode(HttpStatus.OK.value())
                .extract().body().as(JobOfferDetailsOutputDTO.class);

        assertEquals(2, jobOfferDetailsOutputDTO.technologies().size());
        retainedTechnology = moopTestService.findTechnologyById(technologyList.get(1).getId());
        Technology newTechnology = moopTestService.findTechnologyById(technologyList.get(2).getId());
        Technology removedTechnology = moopTestService.findTechnologyById(technologyList.getFirst().getId());
        assertEquals(retainedTechnologyJobCount, retainedTechnology.getJobOfferCount());
        assertEquals(newTechnologyJobCount + 1, newTechnology.getJobOfferCount());
        assertEquals(Set.of(retainedTechnology.getId(), newTechnology.getId()),
                jobOfferDetailsOutputDTO.technologies().stream().map(TechnologyOutputDTO::id).collect(Collectors.toSet()));
        assertEquals(removedTechnologyJobCount - 1, removedTechnology.getJobOfferCount());
    }

    @Test
    void shouldNotRemoveTechnologiesInPublishedOffer_Conflict() {
        JobOfferUpdateDTO updateDTO = new JobOfferUpdateDTO(jobOfferList.getFirst().getId(), 0L, null,
                null, null,
                null, null, null, null, null, null, Set.of(), null);

        String ifMatch = updateDTO.obtainEtag();
        RestAssured.given()
                .contentType(ContentType.JSON).header(HttpHeaders.IF_MATCH, ifMatch).body(updateDTO).cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .patch(BASE_URI).then().statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldRemoveTechnologiesInPendingOffer() {
        JobOfferUpdateDTO updateDTO = new JobOfferUpdateDTO(jobOfferList.get(2).getId(), 0L, null,
                null, null,
                null, null, null, null, null, null, Set.of(), null);

        String ifMatch = updateDTO.obtainEtag();
        JobOfferDetailsOutputDTO jobOfferDetailsOutputDTO = RestAssured.given()
                .contentType(ContentType.JSON).header(HttpHeaders.IF_MATCH, ifMatch).body(updateDTO).cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .patch(BASE_URI).then().statusCode(HttpStatus.OK.value()).extract().body().as(JobOfferDetailsOutputDTO.class);
        assertEquals(0, jobOfferDetailsOutputDTO.technologies().size());


    }

    @Test
    void shouldNotUpdateArchivedJobOffer_NotFound() {
        String newTitle = "aaa";
        JobOfferUpdateDTO updateDTO = new JobOfferUpdateDTO(jobOfferList.get(1).getId(), 0L, newTitle,
                null, null,
                null, null, null, null, null, null, null, null);

        String ifMatch = updateDTO.obtainEtag();
        RestAssured.given()
                .contentType(ContentType.JSON).header(HttpHeaders.IF_MATCH, ifMatch).body(updateDTO).cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .patch(BASE_URI).then().statusCode(HttpStatus.NOT_FOUND.value());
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
