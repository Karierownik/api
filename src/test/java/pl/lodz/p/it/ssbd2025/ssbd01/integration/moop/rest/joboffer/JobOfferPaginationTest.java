package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.PageDTOWithLinks;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferOutputDTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JobOfferPaginationTest extends JobOfferIntegrationTestBase {

    @Test
    void shouldReturnPageOfJobOffers() {

        var response = RestAssured.given()
                .queryParam("size", 1)
                .queryParam("page", 1)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });

        assertEquals(1, response.size());
        assertEquals(1, response.content().size());
        assertEquals(jobOfferList.size(), response.totalPages());
        assertEquals(jobOfferList.size(), response.totalElements());

    }

    @Test
    void shouldReturnPageOfJobOffers_InvalidSize() {
        var response = RestAssured.given()
                .queryParam("size", -10)
                .queryParam("page", 0)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });


        assertEquals(20, response.size());
        assertEquals(jobOfferList.size(), response.content().size());


    }

    @Test
    void shouldReturnPageOfJobOffers_InvalidPage() {
        var response = RestAssured.given()
                .queryParam("size", 10)
                .queryParam("page", 500)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });


        assertEquals(10, response.size());
        assertEquals(0, response.content().size());


    }

    @Test
    void shouldReturnPageOfJobOffers_PreviousPageNull() {
        var response = RestAssured.given()
                .queryParam("size", 1)
                .queryParam("page", 0)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });
        assertEquals(1, response.size());
        assertEquals(1, response.content().size());
        assertNull(response.previousPage());
        assertEquals("/job-offers?page=1&size=1", response.nextPage());
    }

    @Test
    void shouldReturnPageOfJobOffers_NextPageNull() {
        var response = RestAssured.given()
                .queryParam("size", 1)
                .queryParam("page", 2)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });

        assertEquals(1, response.size());
        assertEquals(1, response.content().size());
        assertEquals("/job-offers?page=1&size=1", response.previousPage());
        assertNull(response.nextPage());
    }

    @Test
    void shouldReturnPageOfJobOffers_CorrectLinks() {
        var response = RestAssured.given()
                .queryParam("size", 1)
                .queryParam("page", 1)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .as(new TypeRef<PageDTOWithLinks<JobOfferOutputDTO>>() {
                });

        assertEquals(1, response.size());
        assertEquals(1, response.content().size());
        assertEquals("/job-offers?page=0&size=1", response.previousPage());
        assertEquals("/job-offers?page=2&size=1",response.nextPage());
    }
}
