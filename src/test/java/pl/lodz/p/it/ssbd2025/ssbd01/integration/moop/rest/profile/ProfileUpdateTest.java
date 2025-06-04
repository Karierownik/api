package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.profile;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ProfileUpdateTest extends ProfileIntegrationTestBase {

    @Test
    void shouldUpdateProfile() {
        Profile candidateProfile = new Profile();
        candidateProfile.setAccount(candidate);
        moopTestService.saveAndFlush(candidateProfile);

        Response updateResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String etag = updateResponse.getHeader("ETag");
        String id = updateResponse.jsonPath().get("id");
        Long version = updateResponse.jsonPath().getLong("version");

        Set<UUID> technologies = Set.of(technologyList.get(0).getId(), technologyList.get(1).getId());
        Set<UUID> locations = Set.of(locationList.get(0).getId(), locationList.get(1).getId());

        ProfileUpdateDTO updateDTO = new ProfileUpdateDTO(
                UUID.fromString(id), version, technologies, WorkMode.HYBRID, EmploymentType.PART_TIME, locations);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("If-Match", etag)
                .body(updateDTO)
                .put(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value());

        Profile updatedProfile = moopTestService.findByAccountLogin(candidate.getLogin());
        assertEquals(technologies.size(), updatedProfile.getTechnologies().size());
        assertEquals(locations.size(), updatedProfile.getPreferredLocations().size());
        assertEquals(WorkMode.HYBRID, updatedProfile.getPreferredWorkMode());
        assertEquals(EmploymentType.PART_TIME, updatedProfile.getEmploymentType());
    }

    @Test
    void shouldUpdateProfile_ShouldClearTechnologiesAndLocations() {
        Profile candidateProfile = new Profile();
        candidateProfile.setAccount(candidate);
        moopTestService.saveAndFlush(candidateProfile);

        Response updateResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String etag = updateResponse.getHeader("ETag");
        String id = updateResponse.jsonPath().get("id");
        Long version = updateResponse.jsonPath().getLong("version");

        Set<UUID> technologies = Set.of();
        Set<UUID> locations = Set.of();

        ProfileUpdateDTO updateDTO = new ProfileUpdateDTO(
                UUID.fromString(id), version, technologies, WorkMode.HYBRID, EmploymentType.PART_TIME, locations);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("If-Match", etag)
                .body(updateDTO)
                .put(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value());

        Profile updatedProfile = moopTestService.findByAccountLogin(candidate.getLogin());
        assertEquals(0, updatedProfile.getTechnologies().size());
        assertEquals(0, updatedProfile.getPreferredLocations().size());
    }

    @Test
    void shouldNotUpdateProfile_LocationNotFound() {
        Profile candidateProfile = new Profile();
        candidateProfile.setAccount(candidate);
        moopTestService.saveAndFlush(candidateProfile);

        Response updateResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String etag = updateResponse.getHeader("ETag");
        String id = updateResponse.jsonPath().get("id");
        Long version = updateResponse.jsonPath().getLong("version");

        Set<UUID> technologies = Set.of(technologyList.get(0).getId(), technologyList.get(1).getId());
        Set<UUID> locations = Set.of(UUID.randomUUID());

        ProfileUpdateDTO updateDTO = new ProfileUpdateDTO(
                UUID.fromString(id), version, technologies, WorkMode.HYBRID, EmploymentType.PART_TIME, locations);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("If-Match", etag)
                .body(updateDTO)
                .put(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    void shouldNotUpdateProfile_TechnologyNotFound() {
        Profile candidateProfile = new Profile();
        candidateProfile.setAccount(candidate);
        moopTestService.saveAndFlush(candidateProfile);

        Response updateResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String etag = updateResponse.getHeader("ETag");
        String id = updateResponse.jsonPath().get("id");
        Long version = updateResponse.jsonPath().getLong("version");

        Set<UUID> technologies = Set.of(UUID.randomUUID());
        Set<UUID> locations = Set.of(locationList.get(0).getId(), locationList.get(1).getId());

        ProfileUpdateDTO updateDTO = new ProfileUpdateDTO(
                UUID.fromString(id), version, technologies, WorkMode.HYBRID, EmploymentType.PART_TIME, locations);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("If-Match", etag)
                .body(updateDTO)
                .put(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    void shouldNotUpdateProfile_PreconditionFailed() {
        Profile candidateProfile = new Profile();
        candidateProfile.setAccount(candidate);
        moopTestService.saveAndFlush(candidateProfile);

        Response updateResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI + "/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String id = updateResponse.jsonPath().get("id");
        Long version = updateResponse.jsonPath().getLong("version");

        Set<UUID> technologies = Set.of(technologyList.get(0).getId(), technologyList.get(1).getId());
        Set<UUID> locations = Set.of(locationList.get(0).getId(), locationList.get(1).getId());

        ProfileUpdateDTO updateDTO = new ProfileUpdateDTO(
                UUID.fromString(id), version, technologies, WorkMode.HYBRID, EmploymentType.PART_TIME, locations);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("If-Match", "invalid-etag")
                .body(updateDTO)
                .put(BASE_URI)
                .then()
                .statusCode(HttpStatus.PRECONDITION_FAILED.value());
    }

    @Test
    void shouldNotUpdateProfile_Unauthorized() {
        Profile candidateProfile = new Profile();
        candidateProfile.setAccount(candidate);
        moopTestService.saveAndFlush(candidateProfile);

        Set<UUID> technologies = Set.of(technologyList.get(0).getId(), technologyList.get(1).getId());
        Set<UUID> locations = Set.of(locationList.get(0).getId(), locationList.get(1).getId());

        ProfileUpdateDTO updateDTO = new ProfileUpdateDTO(
                candidateProfile.getId(), candidateProfile.getVersion(), technologies, WorkMode.HYBRID, EmploymentType.PART_TIME, locations);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(updateDTO)
                .put(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldNotUpdateProfile_Forbidden() {
        Profile candidateProfile = new Profile();
        candidateProfile.setAccount(candidate);
        moopTestService.saveAndFlush(candidateProfile);

        ProfileUpdateDTO updateDTO = new ProfileUpdateDTO(
                candidateProfile.getId(), candidateProfile.getVersion(), Set.of(), WorkMode.HYBRID, EmploymentType.PART_TIME, Set.of());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("If-Match", "invalid-etag")
                .body(updateDTO)
                .put(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }
}
