package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferState;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JobOfferArchiveTest extends JobOfferIntegrationTestBase {

    private JobOffer createdJobOffer;

    @BeforeEach
    void setUpJobOffer() {
        JobOfferCreateDTO jobOfferCreateDTO = getJobOfferCreateDTO();

        // Create
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        createdJobOffer = moopTestService.findJobOfferByTitle(jobOfferCreateDTO.title());
        assertThat(createdJobOffer.getTechnologies()).isNotEmpty();

        if (createdJobOffer.getState() != JobOfferState.PUBLISHED) {
            RestAssured.given()
                    .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                    .post(BASE_URI + "/" + createdJobOffer.getId() + "/publish")
                    .then()
                    .statusCode(HttpStatus.OK.value());
            createdJobOffer = moopTestService.findJobOfferById(createdJobOffer.getId());
            assertThat(createdJobOffer.getState()).isEqualTo(JobOfferState.PUBLISHED);
        }
    }

    @NotNull
    private JobOfferCreateDTO getJobOfferCreateDTO() {
        UUID specialisationId = specialisationList.getFirst().getId();
        UUID locationId = locationList.getFirst().getId();
        UUID companyId = companyList.getFirst().getId();
        Set<UUID> technologies = Set.of(technologyList.get(0).getId(), technologyList.get(1).getId());

        return new JobOfferCreateDTO(
                "DevOps Engineer",
                "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you.",
                companyId,
                locationId,
                WorkMode.HYBRID,
                EmploymentType.NO_PREFERENCE,
                "",
                "Architecture",
                specialisationId,
                technologies,
                LocalDate.now().plusDays(5)
        );
    }

    @Test
    void shouldCreatePublishAndArchiveJobOfferWithTechnology() {
        // Archive
        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + createdJobOffer.getId() + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());

        JobOffer archivedJobOffer = moopTestService.findJobOfferById(createdJobOffer.getId());
        assertThat(archivedJobOffer.getState()).isEqualTo(JobOfferState.ARCHIVED);
        assertThat(archivedJobOffer.getTechnologies()).isEmpty();
    }

    @Test
    void shouldCreatePublishAndArchiveJobOfferWithTechnologyWithCount() {
        // Collect technology IDs and counts before archiving
        var techIds = createdJobOffer.getTechnologies().stream()
                .map(t -> t.getId())
                .toList();
        var countsBefore = techIds.stream()
                .map(id -> moopTestService.findTechnologyById(id).getJobOfferCount())
                .toList();

        // Archive
        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + createdJobOffer.getId() + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());

        var archivedJobOffer = moopTestService.findJobOfferById(createdJobOffer.getId());
        assertThat(archivedJobOffer.getState()).isEqualTo(JobOfferState.ARCHIVED);
        assertThat(archivedJobOffer.getTechnologies()).isEmpty();

        // Assert jobOfferCount decreased by 1 for each technology
        for (int i = 0; i < techIds.size(); i++) {
            int countAfter = moopTestService.findTechnologyById(techIds.get(i)).getJobOfferCount();
            assertThat(countAfter).isEqualTo(countsBefore.get(i) - 1);
        }
    }

    @Test
    void shouldNotArchiveJobOffer_UnauthorizedTest() {
        RestAssured.given()
                .post(BASE_URI + "/" + createdJobOffer.getId() + "/archive")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        assertThat(moopTestService.findJobOfferById(createdJobOffer.getId()).getState())
                .isNotEqualTo(JobOfferState.ARCHIVED);
    }

    @Test
    void shouldNotArchiveJobOffer_ForbiddenTest() {
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .post(BASE_URI + "/" + createdJobOffer.getId() + "/archive")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .post(BASE_URI + "/" + createdJobOffer.getId() + "/archive")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        assertThat(moopTestService.findJobOfferById(createdJobOffer.getId()).getState())
                .isNotEqualTo(JobOfferState.ARCHIVED);
    }

    @Test
    void shouldNotArchiveJobOffer_AlreadyArchivedTest() {
        // Archive first
        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + createdJobOffer.getId() + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());

        LocalDateTime ogDate = moopTestService.findJobOfferById(createdJobOffer.getId()).getModifiedAt().truncatedTo(ChronoUnit.MILLIS);

        // Archive again (idempotent)
        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + createdJobOffer.getId() + "/archive")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        LocalDateTime archivedDate = moopTestService.findJobOfferById(createdJobOffer.getId()).getModifiedAt().truncatedTo(ChronoUnit.MILLIS);

        assertThat(moopTestService.findJobOfferById(createdJobOffer.getId()).getState())
                .isEqualTo(JobOfferState.ARCHIVED);
        assertThat(archivedDate).isEqualTo(ogDate);
    }

    @Test
    void shouldNotChangeModifiedAtField_AlreadyArchivedTest2() {
        // Archive first
        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + createdJobOffer.getId() + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());

        LocalDateTime archiveDate = moopTestService.findJobOfferById(createdJobOffer.getId()).getModifiedAt().truncatedTo(ChronoUnit.MILLIS);
        assertThat(moopTestService.findJobOfferById(createdJobOffer.getId()).getState())
                .isEqualTo(JobOfferState.ARCHIVED);

        // Archive again
        RestAssured.given()
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .post(BASE_URI + "/" + createdJobOffer.getId() + "/archive")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        LocalDateTime archiveDate2 = moopTestService.findJobOfferById(createdJobOffer.getId()).getModifiedAt().truncatedTo(ChronoUnit.MILLIS);
        assertThat(archiveDate).isEqualTo(archiveDate2);
    }
}