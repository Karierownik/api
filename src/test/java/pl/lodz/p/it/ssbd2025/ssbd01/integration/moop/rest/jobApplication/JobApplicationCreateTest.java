package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.jobApplication;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BadFileTypeException;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

class JobApplicationCreateTest extends JobApplicationIntegrationTestBase {

    @Test
    void shouldCreateJobApplication() throws IOException {
        moopTestService.createJobOfferApplicationForCandidate(jobOfferList.getLast(), candidate);
        UUID jobOfferId = jobOfferList.get(1).getId();
        MockMultipartFile cvFile = new MockMultipartFile("cvFile", "cvPath", "application/pdf", "cvContent".getBytes());
        when(storageService.uploadApplicationPdfFile(any())).thenReturn("cv/path/file.pdf");
        String location = RestAssured.given().with()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .multiPart("file",cvFile.getName(), cvFile.getBytes(), MediaType.APPLICATION_PDF_VALUE)
                .post("/api/job-offer-applications/%s".formatted(jobOfferId))
                .then().statusCode(HttpStatus.CREATED.value())
                .extract().header("Location");
        String jobApplicationId = location.substring(location.lastIndexOf('/') + 1);
        JobApplication createdJobApplication = moopTestService.findJobApplicationById(UUID.fromString(jobApplicationId));
        assertEquals(createdJobApplication.getJobOffer().getId(), jobOfferList.get(1).getId());
        assertEquals(createdJobApplication.getProfile().getId(), profile.getId());
    }

    @Test
    void shouldNotCreateJobApplication_LimitExceeded() throws IOException {
        moopTestService.createJobOfferApplicationForCandidate(jobOfferList.getLast(), candidate);
        UUID jobOfferId = jobOfferList.get(1).getId();
        MockMultipartFile cvFile = new MockMultipartFile("cvFile", "cvPath", "application/pdf", "cvContent".getBytes());
        when(storageService.uploadApplicationPdfFile(any())).thenReturn("cv/path/file.pdf");
        String location = RestAssured.given().with()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .multiPart("file",cvFile.getName(), cvFile.getBytes(), MediaType.APPLICATION_PDF_VALUE)
                .post("/api/job-offer-applications/%s".formatted(jobOfferId))
                .then().statusCode(HttpStatus.CREATED.value())
                .extract().header("Location");
        String jobApplicationId = location.substring(location.lastIndexOf('/') + 1);
        assertDoesNotThrow(()-> moopTestService.findJobApplicationById(UUID.fromString(jobApplicationId)));

       RestAssured.given().with()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .multiPart("file",cvFile.getName(), cvFile.getBytes(), MediaType.APPLICATION_PDF_VALUE)
                .post("/api/job-offer-applications/%s".formatted(jobOfferId))
                .then().statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldNotCreateJobApplication_JobApplicationAlreadyExists() throws IOException {

        moopTestService.createJobOfferApplicationForCandidate(jobOfferList.get(1), candidate);
        UUID jobOfferId = jobOfferList.get(1).getId();
        MockMultipartFile cvFile = new MockMultipartFile("cvFile", "cvPath", "application/pdf", "cvContent".getBytes());
        when(storageService.uploadApplicationPdfFile(any())).thenReturn("cv/path/file.pdf");
        RestAssured.given().with()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .multiPart("file",cvFile.getName(), cvFile.getBytes(), MediaType.APPLICATION_PDF_VALUE)
                .post("/api/job-offer-applications/%s".formatted(jobOfferId))
                .then().statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldNotCreateJobApplication_JobOfferNotFound() throws IOException {
        UUID jobOfferId = jobOfferList.getFirst().getId();
        MockMultipartFile cvFile = new MockMultipartFile("cvFile", "cvPath", "application/pdf", "cvContent".getBytes());
        RestAssured.given().with()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .multiPart("file",cvFile.getName(), cvFile.getBytes(), MediaType.APPLICATION_PDF_VALUE)
                .post("/api/job-offer-applications/%s".formatted(jobOfferId))
                .then().statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    void shouldNotCreateJobApplication_NoFileAttachedException() {
        // Given
        UUID jobOfferId = jobOfferList.getFirst().getId();

        RestAssured.given().with()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .post("/api/job-offer-applications/%s".formatted(jobOfferId))
                .then()
                .statusCode((HttpStatus.UNSUPPORTED_MEDIA_TYPE.value()));
    }

    @Test
    void shouldNotCreateJobApplication_BadFileTypeException() throws IOException {
        UUID jobOfferId = jobOfferList.getFirst().getId();

        MockMultipartFile cvFile = new MockMultipartFile("cvFile", "cvPath", "text/csv", "cvContent".getBytes());

        doThrow(new BadFileTypeException()).when(storageService).validateIsPDf(any());

        RestAssured.given().with()
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .multiPart("file",cvFile.getName(), cvFile.getBytes(), MediaType.TEXT_PLAIN_VALUE)
                .post("/api/job-offer-applications/%s".formatted(jobOfferId))
                .then()
                .statusCode((HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    void shouldNotCreateJobApplication_Unauthorized() {
        UUID jobOfferId = jobOfferList.getFirst().getId();
        RestAssured.given().with()
                .post("/api/job-offer-applications/%s".formatted(jobOfferId))
                .then()
                .statusCode((HttpStatus.UNAUTHORIZED.value()));
    }

    @Test
    void shouldNotCreateJobApplication_Forbidden() throws IOException {
        UUID jobOfferId = jobOfferList.getFirst().getId();
        MockMultipartFile cvFile = new MockMultipartFile("cvFile", "cvPath", "text/csv", "cvContent".getBytes());
        RestAssured.given().with()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .multiPart("file", cvFile.getName(), cvFile.getBytes(), MediaType.TEXT_PLAIN_VALUE)
                .post("/api/job-offer-applications/%s".formatted(jobOfferId))
                .then()
                .statusCode((HttpStatus.FORBIDDEN.value()));
    }
}
