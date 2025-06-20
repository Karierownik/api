package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.hash.JobOfferHashGenerator;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class JobOfferCreateTest extends JobOfferIntegrationTestBase {

    @Test
    void shouldCreateJobOfferTest() {
        JobOfferCreateDTO jobOfferCreateDTO = getJobOfferCreateDTO();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        assertDoesNotThrow(() -> {
            moopTestService.findJobOfferByTitle(jobOfferCreateDTO.title());
        });

        // check all job offer fields
        JobOffer foundJobOffer = moopTestService.findJobOfferByTitle(jobOfferCreateDTO.title());
        assertEquals(jobOfferCreateDTO.content(), foundJobOffer.getContent());
        assertEquals(jobOfferCreateDTO.companyId(), foundJobOffer.getCompany().getId());
        assertEquals(jobOfferCreateDTO.locationId(), foundJobOffer.getLocation().getId());
        assertEquals(jobOfferCreateDTO.workMode(), foundJobOffer.getWorkMode());
        assertEquals(jobOfferCreateDTO.employmentType(), foundJobOffer.getEmploymentType());
        assertEquals("", foundJobOffer.getOriginUrl());
        assertEquals(jobOfferCreateDTO.expertiseArea(), foundJobOffer.getExpertiseArea());
        assertEquals(jobOfferCreateDTO.specialisationId(), foundJobOffer.getSpecialisation().getId());
        assertEquals(jobOfferCreateDTO.technologyIds().size(), foundJobOffer.getTechnologies().size());
        assertEquals(JobOfferState.PUBLISHED, foundJobOffer.getState());
        assertEquals(jobOfferCreateDTO.expirationDate(), foundJobOffer.getExpirationDate());

        //check if job offer counter increased
        Technology technology1 = moopTestService.findTechnologyById(technologyList.get(0).getId());
        Technology technology2 = moopTestService.findTechnologyById(technologyList.get(1).getId());
        assertEquals(technologyList.get(0).getJobOfferCount() + 1, technology1.getJobOfferCount());
        assertEquals(technologyList.get(1).getJobOfferCount() + 1, technology2.getJobOfferCount());

        //check if job offer hash was created
        String jobOfferHash = JobOfferHashGenerator.generateHash(jobOfferCreateDTO.title(), jobOfferCreateDTO.content());
        assertTrue(moopTestService.existsJobOfferHashByContent(jobOfferHash));
        assertEquals(foundJobOffer.getJobOfferHash().getContent(), jobOfferHash);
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
    void shouldNotCreateJobOffer_UnauthorizedTest() {
        JobOfferCreateDTO jobOfferCreateDTO = getJobOfferCreateDTO();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_ForbiddenTest() {
        JobOfferCreateDTO jobOfferCreateDTO = getJobOfferCreateDTO();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_SpecialisationNotFoundTest() {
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
                "Architecture & Development",
                UUID.randomUUID(), // nieistniejący specjalisationId
                Set.of(technologyList.get(0).getId(), technologyList.get(1).getId()),
                null
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_LocationNotFoundTest() {
        JobOfferCreateDTO jobOfferCreateDTO = new JobOfferCreateDTO(
                "DevOps Engineer",
                "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you.",
                companyList.getFirst().getId(),
                UUID.randomUUID(), // nieistniejący locationId
                WorkMode.HYBRID,
                EmploymentType.NO_PREFERENCE,
                "",
                "Architecture & Development",
                specialisationList.getFirst().getId(),
                Set.of(technologyList.get(0).getId(), technologyList.get(1).getId()),
                null
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_CompanyNotFoundTest() {
        JobOfferCreateDTO jobOfferCreateDTO = new JobOfferCreateDTO(
                "DevOps Engineer",
                "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you.",
                UUID.randomUUID(), // nieistniejący companyId
                locationList.getFirst().getId(),
                WorkMode.HYBRID,
                EmploymentType.NO_PREFERENCE,
                "",
                "Architecture & Development",
                specialisationList.getFirst().getId(),
                Set.of(technologyList.get(0).getId(), technologyList.get(1).getId()),
                null
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_TechnologyNotFoundTest() {
        UUID invalidTechnologyId = UUID.randomUUID();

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
                "Architecture & Development",
                specialisationList.getFirst().getId(),
                Set.of(technologyList.getFirst().getId(), invalidTechnologyId),
                null
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_DuplicatedJobOfferTest() {
        JobOfferCreateDTO jobOfferCreateDTO = getJobOfferCreateDTO();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        // Attempt to create the same job offer again
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(4); // 3 existing + 1 created
    }

    @Test
    void shouldNotCrateJobOffer_EmptyTitleTest() {
        JobOfferCreateDTO jobOfferCreateDTO = new JobOfferCreateDTO(
                "",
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
                "Architecture & Development",
                specialisationList.getFirst().getId(),
                Set.of(technologyList.get(0).getId(), technologyList.get(1).getId()),
                null
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_ContentTooShortTest() {
        JobOfferCreateDTO jobOfferCreateDTO = new JobOfferCreateDTO(
                "DevOps Engineer",
                "We are looking",
                companyList.getFirst().getId(),
                locationList.getFirst().getId(),
                WorkMode.HYBRID,
                EmploymentType.NO_PREFERENCE,
                "",
                "Architecture & Development",
                specialisationList.getFirst().getId(),
                Set.of(technologyList.get(0).getId(), technologyList.get(1).getId()),
                null
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_CompanyIdNullTest() {
        JobOfferCreateDTO jobOfferCreateDTO = new JobOfferCreateDTO(
                "DevOps Engineer",
                "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you." +
                        "We are looking for a DevOps Engineer to join our team. But we are not going to pay you.",
                null, // companyId is null
                locationList.getFirst().getId(),
                WorkMode.HYBRID,
                EmploymentType.NO_PREFERENCE,
                "",
                "Architecture & Development",
                specialisationList.getFirst().getId(),
                Set.of(technologyList.get(0).getId(), technologyList.get(1).getId()),
                null
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_InvalidOriginUrlTest() {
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
                "invalid-url", // invalid URL
                "Architecture & Development",
                specialisationList.getFirst().getId(),
                Set.of(technologyList.get(0).getId(), technologyList.get(1).getId()),
                null
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }

    @Test
    void shouldNotCreateJobOffer_TechnologyListEmpty() {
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
                "Architecture & Development",
                specialisationList.getFirst().getId(),
                Set.of(),
                null
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOfferCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        assertThat(moopTestService.findAllJobOffers()).hasSize(3);
    }
}
