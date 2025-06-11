package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.internal;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferSystemCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer.JobOfferIntegrationTestBase;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.formatters.LocationFormatter;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobOfferMapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

class JobOfferSystemCreateTest extends InternalIntegrationTestBase {

    @Test
    void shouldCreateJobOffer() {
        moopTestService.deleteJobOffersInBatch();
        List<JobOfferSystemCreateDTO> dtoList = List.of(
                new JobOfferSystemCreateDTO(
                        "Senior Java Developer",
                        "New York, NY",
                        "TechCorp Inc.",
                        "Looking for an experienced Java developer with Spring Boot knowledge",
                        "full-time",
                        "Software Engineering",
                        "full-time",
                        "IT Jobs",
                        "java-developer",
                        "https://example.com/jobs/java-dev-123"
                ),
                new JobOfferSystemCreateDTO(
                        "Frontend React Engineer",
                        "Remote",
                        "WebSolutions LLC",
                        "Join our team to build amazing user interfaces with React",
                        "Contract",
                        "Frontend Development",
                        "Remote",
                        "Web Development",
                        "react-js",
                        "https://example.com/jobs/frontend-456"
                ),
                new JobOfferSystemCreateDTO(
                        "Data Scientist",
                        "Boston, MA",
                        "DataAnalytics Co.",
                        "Work with big data and machine learning models",
                        "Full-time",
                        "Data Science",
                        "part-time",
                        "Data Jobs",
                        "data-science",
                        "https://example.com/jobs/data-scientist-789"
                ),
                new JobOfferSystemCreateDTO(
                        "DevOps Engineer",
                        "Austin, TX",
                        "CloudServices Ltd.",
                        "Implement CI/CD pipelines and cloud infrastructure",
                        "Full-time",
                        "Operations",
                        "On-site",
                        "IT Jobs",
                        "devops",
                        "https://example.com/jobs/devops-321"
                ),
                new JobOfferSystemCreateDTO(
                        "UX Designer",
                        "",
                        "DesignHub",
                        "Create beautiful user experiences for our products",
                        "Part-time",
                        "Design",
                        "Hybrid",
                        "Design Jobs",
                        "ux-design",
                        "https://example.com/jobs/ux-designer-654"
                )
        );
        RestAssured.given()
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
            assertEquals(LocationFormatter.unifyLocationName(expected.location()), actual.getLocation().getName());
            assertEquals(expected.company(), actual.getCompany().getName());
            assertEquals(expected.description(), actual.getContent());
            assertEquals(expected.redirectUrl(), actual.getOriginUrl());
        });
    }

}
