package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.internal;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferSystemCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.formatters.LocationFormatter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class JobOfferSystemCreateTest extends InternalIntegrationTestBase {

    @Test
    void shouldCreateJobOffer() {
        moopTestService.deleteJobOffersInBatch();
        List<JobOfferSystemCreateDTO> dtoList = List.of(
                new JobOfferSystemCreateDTO(
                        "Senior Java Developer",
                        "New York",
                        "TechCorp Inc.",
                        "Content ".repeat(100),
                        "full-time",
                        "Software Engineering",
                        "full-time",
                        "IT Jobs",
                        "java-developer",
                        "https://example.com/jobs/java-dev-123",
                        "https://example.com/jobs/java-dev-123",
                        List.of()
                ),
                new JobOfferSystemCreateDTO(
                        "Frontend React Engineer",
                        "Remote",
                        "WebSolutions LLC",
                        "Content ".repeat(100),
                        "Contract",
                        "Frontend Development",
                        "Remote",
                        "Web Development",
                        "react-js",
                        "https://example.com/jobs/frontend-456",
                        "https://example.com/jobs/frontend-456",
                        List.of()
                ),
                new JobOfferSystemCreateDTO(
                        "Data Scientist",
                        "Boston",
                        "DataAnalytics Co.",
                        "Content ".repeat(100),
                        "Full-time",
                        "Data Science",
                        "part-time",
                        "Data Jobs",
                        "data-science",
                        "https://example.com/jobs/data-scientist-789",
                        "https://example.com/jobs/data-scientist-789",
                        List.of()
                ),
                new JobOfferSystemCreateDTO(
                        "DevOps Engineer",
                        "Austin",
                        "CloudServices Ltd.",
                        "Content ".repeat(100),
                        "Full-time",
                        "Operations",
                        "On-site",
                        "IT Jobs",
                        "devops",
                        "https://example.com/jobs/devops-321",
                        "https://example.com/jobs/devops-321",
                        List.of(new TechnologyCreateDTO("Test", "1001010101100110"))
                ),
                new JobOfferSystemCreateDTO(
                        "UX Designer",
                        "",
                        "DesignHub",
                        "Content ".repeat(100),
                        "Part-time",
                        "Design",
                        "Hybrid",
                        "Design Jobs",
                        "ux-design",
                        "https://example.com/jobs/ux-designer-654",
                        "https://example.com/jobs/ux-designer-654",
                        List.of(new TechnologyCreateDTO("Test", "1001010101100110"))
                )
        );
        RestAssured.given()
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dtoList)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value());

        List<JobOffer> jobOfferList = moopTestService.findAllJobOffers();

        assertEquals(dtoList.size(), jobOfferList.size());

        Map<String, JobOfferSystemCreateDTO> expectedMap = dtoList.stream()
                .collect(Collectors.toMap(JobOfferSystemCreateDTO::title, Function.identity()));

        Map<String, JobOffer> actualMap = jobOfferList.stream()
                .collect(Collectors.toMap(JobOffer::getTitle, Function.identity()));

        expectedMap.forEach((title, expected) -> {
            assertTrue(actualMap.containsKey(title), "Job offer with title '" + title + "' not found");

            JobOffer actual = actualMap.get(title);
            assertEquals(expected.title(), actual.getTitle());
            assertEquals(expected.company(), actual.getCompany().getName());
            assertEquals(expected.description(), actual.getContent());
            assertEquals(expected.redirectUrl(), actual.getOriginUrl());
            if (expected.location() == null || expected.location().isBlank()) {
                assertNull(actual.getLocation(), "Expected location to be null for empty input, but was: " + actual.getLocation());
            } else {
                assertNotNull(actual.getLocation(), "Expected location to not be null for non-empty input");
                assertEquals(LocationFormatter.unifyLocationName(expected.location()), actual.getLocation().getName());
            }
        });
    }

    @Test
    void shouldCreateJobOffer_WithTechnologies() {
        moopTestService.deleteJobOffersInBatch();
        JobOfferSystemCreateDTO createDTO = new JobOfferSystemCreateDTO(
                "Senior Java Developer",
                "New York",
                "TechCorp Inc.",
                "Content ".repeat(100),
                "full-time",
                "Software Engineering",
                "full-time",
                "IT Jobs",
                "java-developer",
                "https://example.com/jobs/java-dev-123",
                "https://example.com/jobs/java-dev-123",
                List.of(
                        new TechnologyCreateDTO("Technology1", "description1010101010011010101"),
                        new TechnologyCreateDTO("Technology2", "description1010101010101010101")
                )
        );
        List<JobOfferSystemCreateDTO> dtoList = List.of(
                createDTO
        );
        RestAssured.given()
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dtoList)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value());

        createDTO.technologies().forEach(tech -> {
            Optional<Technology> technology = moopTestService.findTechnologyByName(tech.name());
            assertTrue(technology.isPresent());
            Technology actual = technology.get();
            assertEquals(tech.name(), actual.getName());
            assertEquals(tech.description(), actual.getDescription());
        });
    }

    @Test
    void shouldCreateJobOffer_BlankLocation() {
        moopTestService.deleteJobOffersInBatch();
        List<JobOfferSystemCreateDTO> dtoList = List.of(
                new JobOfferSystemCreateDTO(
                        "Senior Java Developer",
                        "",
                        "TechCorp Inc.",
                        "Content ".repeat(100),
                        "full-time",
                        "Software Engineering",
                        "full-time",
                        "IT Jobs",
                        "java-developer",
                        "https://example.com/jobs/java-dev-123",
                        "https://example.com/jobs/java-dev-123",
                        List.of()
                )
        );
        RestAssured.given()
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dtoList)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value());

        List<JobOffer> jobOfferList = moopTestService.findAllJobOffers();
        assertEquals(1, jobOfferList.size());
        JobOffer jobOffer = jobOfferList.getFirst();
        assertNull(jobOffer.getLocation());
    }


}
