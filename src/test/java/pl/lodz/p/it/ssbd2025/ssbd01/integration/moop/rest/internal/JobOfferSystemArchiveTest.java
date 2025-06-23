package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.internal;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.JobOfferNotFoundException;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class JobOfferSystemArchiveTest extends InternalIntegrationTestBase {

    @Test
    void shouldArchiveJobOffer_JobOfferWithStatusPublished() {

        JobOffer jobOfferToArchive = jobOfferList.get(1);

        RestAssured.given()
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .contentType(ContentType.JSON)
                //.cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(List.of(jobOfferToArchive.getId()))
                .post(BASE_URI + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());

        JobOffer archivedJobOffer = moopTestService.findJobOfferById(jobOfferToArchive.getId());

        assertEquals(JobOfferState.ARCHIVED, archivedJobOffer.getState());
        assertTrue(archivedJobOffer.getTechnologies().isEmpty());
        assertEquals(jobOfferToArchive.getVersion() + 1, archivedJobOffer.getVersion());

        jobOfferToArchive.getTechnologies().forEach(tech -> {
            Technology technology = moopTestService.findTechnologyById(tech.getId());
            //check if technology job offer count is decremented
            assertEquals(tech.getJobOfferCount() - 1, technology.getJobOfferCount());
            //check if technology version is incremented
            assertEquals(tech.getVersion() + 1, technology.getVersion());
        });
    }

    @Test
    void shouldDeleteJobOffer_JobOfferWithStatusPending() {

        JobOffer jobOfferToArchive = jobOfferList.get(0);

        RestAssured.given()
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(List.of(jobOfferToArchive.getId()))
                .post(BASE_URI + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());

        assertThrows(JobOfferNotFoundException.class, () -> moopTestService.findJobOfferById(jobOfferToArchive.getId()));

        jobOfferToArchive.getTechnologies().forEach(tech -> {
            Technology technology = moopTestService.findTechnologyById(tech.getId());
            //check if technology job offer count is NOT decremented
            assertEquals(tech.getJobOfferCount(), technology.getJobOfferCount());
            //check if technology version is NOT incremented
            assertEquals(tech.getVersion(), technology.getVersion());
        });
    }

    @Test
    void shouldNotArchiveJobOffer_JobOfferAlreadyArchived() {

        JobOffer jobOfferToArchive = jobOfferList.get(2);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .body(List.of(jobOfferToArchive.getId()))
                .post(BASE_URI + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());

        JobOffer archivedJobOffer = moopTestService.findJobOfferById(jobOfferToArchive.getId());

        assertEquals(JobOfferState.ARCHIVED, archivedJobOffer.getState());
        assertEquals(jobOfferToArchive.getVersion(), archivedJobOffer.getVersion());
    }

    @Test
    void shouldNotArchiveJobOffer_JobOfferIsNotExternal() {

        JobOfferCreateDTO jobOfferCreateDTO = new JobOfferCreateDTO(
                "DevOps Engineer",
                "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you.",
                companyList.getFirst().getId(),
                locationList.getFirst().getId(),
                WorkMode.HYBRID,
                EmploymentType.NO_PREFERENCE,
                "",
                "Architecture",
                specialisationList.getFirst().getId(),
                Set.of(technologyList.get(0).getId(), technologyList.get(1).getId()),
                LocalDate.now().plusDays(5)
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post("/api/job-offers")
                .then()
                .statusCode(HttpStatus.CREATED.value());

        JobOffer jobOffer = moopTestService.findJobOfferByTitle(jobOfferCreateDTO.title());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .body(List.of(jobOffer.getId()))
                .post(BASE_URI + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());

        JobOffer notArchivedJobOffer = moopTestService.findJobOfferById(jobOffer.getId());
        assertNotEquals(JobOfferState.ARCHIVED, notArchivedJobOffer.getState());
        assertEquals(jobOffer.getVersion(), notArchivedJobOffer.getVersion());
    }

    @Test
    void shouldNotFail_ArchivingEmptyList() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .body(List.of())
                .post(BASE_URI + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());
    }

    @Test
    void shouldNotFail_InvalidJobOfferId() {

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .body(List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()))
                .post(BASE_URI + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());
    }
}
