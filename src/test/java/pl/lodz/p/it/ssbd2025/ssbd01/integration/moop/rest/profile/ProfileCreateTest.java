package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.profile;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileNotFoundException;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProfileCreateTest extends ProfileIntegrationTestBase {

    @Test
    void shouldCreateProfile() {
        Set<UUID> technologies = Set.of(technologyList.get(0).getId(), technologyList.get(1).getId());
        Set<UUID> locations = Set.of(locationList.get(0).getId(), locationList.get(1).getId());
        ProfileCreateDTO createDTO = new ProfileCreateDTO(
                technologies, WorkMode.HYBRID, EmploymentType.NO_PREFERENCE, locations);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        assertDoesNotThrow(() -> {
            moopTestService.findByAccountLogin(candidate.getLogin());
        });

        Profile createdProfile = moopTestService.findByAccountLogin(candidate.getLogin());
        assertEquals(technologies.size(), createdProfile.getTechnologies().size());
        assertEquals(locations.size(), createdProfile.getPreferredLocations().size());
        assertEquals(10, createdProfile.getApplicationLimit());
        assertEquals(EmploymentType.NO_PREFERENCE, createdProfile.getEmploymentType());
    }

    @Test
    void shouldCreateProfile_EmptySets() {
        ProfileCreateDTO createDTO = new ProfileCreateDTO(
                Set.of(), WorkMode.HYBRID, EmploymentType.NO_PREFERENCE, Set.of());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        assertDoesNotThrow(() -> {
            moopTestService.findByAccountLogin(candidate.getLogin());
        });

        Profile createdProfile = moopTestService.findByAccountLogin(candidate.getLogin());
        assertEquals(EmploymentType.NO_PREFERENCE, createdProfile.getEmploymentType());
    }

    @Test
    void shouldCreateProfile_EmptyLocationSet() {
        ProfileCreateDTO createDTO = new ProfileCreateDTO(
                Set.of(technologyList.getFirst().getId()), WorkMode.HYBRID, EmploymentType.NO_PREFERENCE, Set.of());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        assertDoesNotThrow(() -> {
            moopTestService.findByAccountLogin(candidate.getLogin());
        });

        Profile createdProfile = moopTestService.findByAccountLogin(candidate.getLogin());
        assertEquals(EmploymentType.NO_PREFERENCE, createdProfile.getEmploymentType());
    }
    @Test
    void shouldCreateProfile_EmptyTechnologySet() {
        ProfileCreateDTO createDTO = new ProfileCreateDTO(
                Set.of(), WorkMode.HYBRID, EmploymentType.NO_PREFERENCE, Set.of(locationList.getFirst().getId()));

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        assertDoesNotThrow(() -> {
            moopTestService.findByAccountLogin(candidate.getLogin());
        });

        Profile createdProfile = moopTestService.findByAccountLogin(candidate.getLogin());
        assertEquals(EmploymentType.NO_PREFERENCE, createdProfile.getEmploymentType());
    }

    @Test
    void shouldNotCreateProfile_ProfileAlreadyExists() {
        Profile candidateProfile = new Profile(candidate, Set.of(), WorkMode.NO_PREFERENCE, EmploymentType.NO_PREFERENCE, Set.of(), 10);
        candidateProfile.setAccount(candidate);
        moopTestService.saveAndFlush(candidateProfile);

        ProfileCreateDTO createDTO = new ProfileCreateDTO(
                Set.of(), WorkMode.HYBRID, EmploymentType.NO_PREFERENCE, Set.of());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldNotCreateProfile_TechnologyDoesNotExist() {
        ProfileCreateDTO createDTO = new ProfileCreateDTO(
                Set.of(UUID.randomUUID()), WorkMode.HYBRID, EmploymentType.NO_PREFERENCE, Set.of());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        String login = candidate.getLogin();
        assertThrows(ProfileNotFoundException.class, () -> moopTestService.findByAccountLogin(login));
    }

    @Test
    void shouldNotCreateProfile_LocationDoesNotExist() {
        ProfileCreateDTO createDTO = new ProfileCreateDTO(
                Set.of(), WorkMode.HYBRID, EmploymentType.NO_PREFERENCE, Set.of(UUID.randomUUID()));

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        String login = candidate.getLogin();
        assertThrows(ProfileNotFoundException.class, () -> moopTestService.findByAccountLogin(login));
    }

    @Test
    void shouldNotCreateProfile_EmploymentTypeIsNull() {
        Set<UUID> technologies = Set.of(technologyList.get(0).getId(), technologyList.get(1).getId());
        Set<UUID> locations = Set.of(locationList.get(0).getId(), locationList.get(1).getId());
        ProfileCreateDTO createDTO = new ProfileCreateDTO(
                technologies, WorkMode.HYBRID, null, locations);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        String login = candidate.getLogin();
        assertThrows(ProfileNotFoundException.class, () -> moopTestService.findByAccountLogin(login));
    }

    @Test
    void shouldNotCreateProfile_WorkModeIsNull() {
        Set<UUID> technologies = Set.of(technologyList.get(0).getId(), technologyList.get(1).getId());
        Set<UUID> locations = Set.of(locationList.get(0).getId(), locationList.get(1).getId());
        ProfileCreateDTO createDTO = new ProfileCreateDTO(
                technologies, null, EmploymentType.NO_PREFERENCE, locations);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

        String login = candidate.getLogin();
        assertThrows(ProfileNotFoundException.class, () -> moopTestService.findByAccountLogin(login));
    }

}
