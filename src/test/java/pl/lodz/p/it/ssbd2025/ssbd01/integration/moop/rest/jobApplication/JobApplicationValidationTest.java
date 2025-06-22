package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.jobApplication;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class JobApplicationValidationTest extends JobApplicationIntegrationTestBase {

    @Autowired
    private Validator validator;

    @Test
    void shouldFailValidation_WhenProfileIsNull() {
        JobApplication invalid = new JobApplication(null, jobOfferList.getFirst(), "cv/path/file.pdf");

        Set<ConstraintViolation<JobApplication>> violations = validator.validate(invalid);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("profile")));
    }

    @Test
    void shouldFailValidation_WhenJobOfferIsNull() {
        JobApplication invalid = new JobApplication(profile, null, "cv/path/file.pdf");

        Set<ConstraintViolation<JobApplication>> violations = validator.validate(invalid);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("jobOffer")));
    }

    @Test
    void shouldFailValidation_WhenCvFilePathIsBlank() {
        JobApplication invalid = new JobApplication(profile, jobOfferList.getFirst(), "  ");

        Set<ConstraintViolation<JobApplication>> violations = validator.validate(invalid);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("cvFilePath")));
    }

    @Test
    void shouldPassValidation_WhenJobApplicationIsValid() {
        JobApplication valid = new JobApplication(profile, jobOfferList.getFirst(), "cv/path/file.pdf");

        Set<ConstraintViolation<JobApplication>> violations = validator.validate(valid);

        assertTrue(violations.isEmpty());
    }
}

