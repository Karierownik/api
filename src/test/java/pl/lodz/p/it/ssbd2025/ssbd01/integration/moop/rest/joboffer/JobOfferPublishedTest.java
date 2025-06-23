package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTOWithLinks;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferState;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.TechnologyNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.TechnologyMapper;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class JobOfferPublishedTest extends JobOfferIntegrationTestBase{


    @Test
    void shouldFindPublishedByTitle() {
        String title = "published";
        String filter = "title=ilike=%s".formatted(title);
        var response = RestAssured.given()
                .queryParam("filter", filter)
                .get(BASE_URI + "/published")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<List<JobOfferOutputDTO>>() {});

        assertThat(response).isNotEmpty();
        response.forEach(jobOffer -> {
            assertThat(jobOffer.title()).containsIgnoringCase(title);
        });


    }

    @Test
    void shouldFilterJobOffersByTitle_ModeratorEndpoint() {
        String title = "pending";
        String filter = "title=ilike=%s".formatted(title);

        var response = RestAssured.given()
                .queryParam("filter", filter)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });

        assertThat(response.content()).isNotEmpty();
        response.content().forEach(jobOffer -> {
            assertThat(jobOffer.title()).containsIgnoringCase(title);
        });
    }

    @Test
    void shouldNotFindArchivedByTitle() {
        String title = "ARCHIVED";
        String filter = "title=ilike=%s".formatted(title);
        RestAssured.given()
                .queryParam("filter", filter)
                .get(BASE_URI + "/published")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        var response = RestAssured.given()
                .queryParam("filter", filter)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });

        assertThat(response.content()).isNotEmpty();
        response.content().forEach(jobOffer -> {
            assertThat(jobOffer.title()).containsIgnoringCase(title);
        });
    }

    @Test
    void shouldNotFindPendingByTitle() {
        String title = "pending";
        String filter = "title=ilike=%s".formatted(title);
        RestAssured.given()
                .queryParam("filter", filter)
                .get(BASE_URI + "/published")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        var response = RestAssured.given()
                .queryParam("filter", filter)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });

        assertThat(response.content()).isNotEmpty();
        response.content().forEach(jobOffer -> {
            assertThat(jobOffer.title()).containsIgnoringCase(title);
        });
    }

    @Test
    void shouldNotFindPendingByState() {
        String filter = "state=ilike=%s".formatted(JobOfferState.PENDING);
        RestAssured.given()
                .queryParam("filter", filter)
                .get(BASE_URI + "/published")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        var response = RestAssured.given()
                .queryParam("filter", filter)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });

        assertThat(response.content()).isNotEmpty();
    }



    @Test
    void shouldFilterJobOffersByTechnology() {
        String technology = technologyList.getFirst().getName();
        String filter = "technologies.name=ilike=\"%s\"".formatted(technology);
        var response = RestAssured.given()
                .queryParam("filter", filter)
                .get(BASE_URI + "/published")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<List<JobOfferOutputDTO>>() {});

        assertThat(response).isNotEmpty();
        Technology mongo = moopTestService.findTechnologyByName(technology).orElseThrow(TechnologyNotFoundException::new);
        response.forEach(jobOffer -> {
            assertThat(jobOffer.technologies()).contains(TechnologyMapper.INSTANCE.toTechnologyOutputDTO(mongo));
        });
    }

    @Test
    void shouldFilterJobOffersBySpecialisation() {
        String specialisation = "Backend";
        String filter = "specialisation.name=ilike=%s".formatted(specialisation);
        var response = RestAssured.given()
                .queryParam("filter", filter)
                .get(BASE_URI + "/published")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<List<JobOfferOutputDTO>>() {});

        assertThat(response).isNotEmpty();
        response.forEach(jobOffer -> {
            assertThat(jobOffer.specialisationName()).containsIgnoringCase(specialisation);
        });
    }

    @Test
    void shouldFilterJobOffersByTitle_NoContent() {
        String title = "Brainfuck";
        String filter = "title=ilike=%s".formatted(title);
        RestAssured.given()
                .queryParam("filter", filter)
                .get(BASE_URI + "/published")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());
    }

    @Test
    void shouldNotFilterJobOffersRSQLParseException_BadRequest() {
        String filter = "title=ilik=Spring";
        RestAssured.given()
                .queryParam("filter", filter)
                .get(BASE_URI + "/published")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotFilterJobOffersRSQLPropertyException_BadRequest() {
        String filter = "company.nonexistentProperty=ilike=Spring";
        RestAssured.given()
                .queryParam("filter", filter)
                .get(BASE_URI + "/published")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }
}
