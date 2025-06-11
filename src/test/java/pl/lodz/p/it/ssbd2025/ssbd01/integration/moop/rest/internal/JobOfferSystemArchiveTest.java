package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.internal;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferSystemCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferState;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class JobOfferSystemArchiveTest extends InternalIntegrationTestBase {

    @Test
    void shouldArchiveJobOffersTest() {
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
                )
        );
        RestAssured.given()
                .contentType(ContentType.JSON)
                //.cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(dtoList)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value());

        List<UUID> jobOffersIds = List.of(
                moopTestService.findJobOfferByTitle("Senior Java Developer").getId(),
                moopTestService.findJobOfferByTitle("Frontend React Engineer").getId()
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                //.cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(jobOffersIds)
                .post(BASE_URI + "/archive")
                .then()
                .statusCode(HttpStatus.OK.value());

        assertEquals(JobOfferState.ARCHIVED, moopTestService.findJobOfferByTitle("Senior Java Developer").getState());
        assertEquals(JobOfferState.ARCHIVED, moopTestService.findJobOfferByTitle("Frontend React Engineer").getState());
    }
}
