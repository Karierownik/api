package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.profile;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.ProfileMapper;

class ProfileGetTest extends ProfileIntegrationTestBase {

    @Test
    void shouldGetProfile() {
        Profile candidateProfile = new Profile();
        candidateProfile.setAccount(candidate);
        Profile profile = moopTestService.saveAndFlush(candidateProfile);
        ProfileOutputDTO outputDTO = ProfileMapper.INSTANCE.toProfileOutputDto(profile);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI+"/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .header("etag","\""+outputDTO.obtainEtag()+"\"");
    }

    @Test
    void shouldNotGetProfile_NotFound() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .get(BASE_URI+"/self")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }
}
