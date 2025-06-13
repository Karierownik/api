package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.specialisation;

import io.restassured.RestAssured;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts.*;

public class SpecialisationCreateTest extends SpecialisationIntegrationTestBase {

    @Test
    void shouldCreateSpecialisation() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "Description for New Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        Specialisation createdSpecialisation = moopTestService.findSpecialisationByName(createDTO.name());
        assertEquals(createDTO.name(), createdSpecialisation.getName());
        assertEquals(createDTO.description(), createdSpecialisation.getDescription());
        assertEquals(createDTO.domainId(), createdSpecialisation.getDomain().getId());
    }

    @Test
    void shouldNotCreateSpecialisation_SpecialisationAlreadyExists() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                specialisationList.getFirst().getName(),
                "Description for Existing Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }

    @Test
    void shouldNotCreateSpecialisation_InvalidDomain() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "Description for New Specialisation",
                UUID.randomUUID()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    void shouldNotCreateSpecialisation_EmptyName() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "",
                "Description for New Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotCreateSpecialisation_EmptyDescription() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "",
                domainList.getLast().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotCreateSpecialisation_Unauthorized() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "Description for New Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldNotCreateSpecialisation_UnauthorizedWithoutCookie() {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                "Specialisation",
                "Description for New Specialisation",
                domainList.getFirst().getId()
        );

        RestAssured.given()
                .contentType("application/json")
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }

    static Stream<Arguments> invalidSpecialisationInputs() {
        return Stream.of(
                Arguments.of("", "Description", UUID.randomUUID(), SPECIALISATION_NAME_BLANK),
                Arguments.of("Specialisation", "", UUID.randomUUID(), SPECIALISATION_DESCRIPTION_BLANK),
                Arguments.of(null, "Description", UUID.randomUUID(), SPECIALISATION_NAME_BLANK),
                Arguments.of("Specialisation", null, UUID.randomUUID(), SPECIALISATION_DESCRIPTION_BLANK),
                Arguments.of("Specialisation", "Description", null, SPECIALISATION_DOMAIN_ID_NULL),
                Arguments.of("A", "Description", UUID.randomUUID(), SPECIALISATION_NAME_TOO_SHORT),
                Arguments.of("Specialisation", "D", UUID.randomUUID(), SPECIALISATION_DESCRIPTION_TOO_SHORT),
                Arguments.of("a".repeat(100), "Description", UUID.randomUUID(), SPECIALISATION_NAME_TOO_LONG),
                Arguments.of("Specialisation", "a".repeat(1000), UUID.randomUUID(), SPECIALISATION_DESCRIPTION_TOO_LONG),
                Arguments.of("Specialisation123", "Description", UUID.randomUUID(), SPECIALISATION_NAME_INVALID_FORMAT),
                Arguments.of("Sp3ci@lis@t!0n", "Description", UUID.randomUUID(), SPECIALISATION_NAME_INVALID_FORMAT)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidSpecialisationInputs")
    void shouldNotCreateSpecialisation_InvalidInputs(String name, String description, UUID domainId, String errorMessage) {
        SpecialisationCreateDTO createDTO = new SpecialisationCreateDTO(
                name,
                description,
                domainId
        );

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(createDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("invalidParams.reason", Matchers.hasItem(errorMessage));
    }
}
