package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.internal;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferHashDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobOfferMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JobOfferHashFetchTest extends InternalIntegrationTestBase {

    @Test
    void shouldFetchHashes() {

        List<JobOfferHashDTO> outputDTOList = RestAssured.given()
                .cookie(systemAuthCookie.getName(), systemAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .get(BASE_URI+"/hash")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });

        List<JobOfferHashDTO> actualList = jobOfferList.stream().filter((JobOffer::isExternalOffer)).map(JobOfferMapper.INSTANCE::toJobOfferHashDTO).toList();
        assertThat(outputDTOList)
                .hasSameSizeAs(actualList)
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .isEqualTo(actualList);

    }

}
