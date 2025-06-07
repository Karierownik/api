package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.company;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanySignedOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.CompanyMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanyUpdateTest extends CompanyIntegrationTestBase {

    @Test
    void shouldUpdateCompany() {
        CompanySignedOutputDTO companySignedOutputDTO = CompanyMapper.INSTANCE.toCompanySignedOutputDTO(companyList.getFirst());
        CompanyUpdateDTO companyUpdateDTO = new CompanyUpdateDTO(companyList.getFirst().getId(), companyList.getFirst().getVersion(), "wasder", "nowaNazwa@emai.com");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", companySignedOutputDTO.obtainEtag())
                .body(companyUpdateDTO)
                .put(BASE_URI + "/" + companyList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.OK.value());

        Optional<Company> companyOptional = moopTestService.findCompanyById(companyList.getFirst().getId());
        assertTrue(companyOptional.isPresent());
        Company company = companyOptional.get();
        assertEquals(companyUpdateDTO.name(), company.getName());
        assertEquals(companyUpdateDTO.email(), company.getEmail());
    }

    @Test
    void shouldNotUpdateCompany_Forbidden() {
        CompanySignedOutputDTO companySignedOutputDTO = CompanyMapper.INSTANCE.toCompanySignedOutputDTO(companyList.getFirst());
        CompanyUpdateDTO companyUpdateDTO = new CompanyUpdateDTO(companySignedOutputDTO.id(), companySignedOutputDTO.version(), "wasder", "nowaNazwa@emai.com");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .header("If-Match", companySignedOutputDTO.obtainEtag())
                .body(companyUpdateDTO)
                .put(BASE_URI + "/" + companySignedOutputDTO.id())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(candidateAuthCookie.getName(), candidateAuthCookie.getValue())
                .header("If-Match", companySignedOutputDTO.obtainEtag())
                .body(companyUpdateDTO)
                .put(BASE_URI + "/" + companySignedOutputDTO.id())
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }


    @Test
    void shouldNotUpdateCompany_WithoutIfMatch() {
        CompanySignedOutputDTO companySignedOutputDTO = CompanyMapper.INSTANCE.toCompanySignedOutputDTO(companyList.getFirst());
        CompanyUpdateDTO companyUpdateDTO = new CompanyUpdateDTO(companySignedOutputDTO.id(), companySignedOutputDTO.version(), "wasder", "nowaNazwa@emai.com");


        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(companyUpdateDTO)
                .put(BASE_URI + "/" + companySignedOutputDTO.id())
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void shouldNotUpdateCompany_PreconditionFailed() {
        CompanySignedOutputDTO companySignedOutputDTO = CompanyMapper.INSTANCE.toCompanySignedOutputDTO(companyList.getFirst());
        CompanyUpdateDTO companyUpdateDTO = new CompanyUpdateDTO(companySignedOutputDTO.id(), companySignedOutputDTO.version(), "wasder", "nowaNazwa@emai.com");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", "invalid etag")
                .body(companyUpdateDTO)
                .put(BASE_URI + "/" + companySignedOutputDTO.id())
                .then()
                .statusCode(HttpStatus.PRECONDITION_FAILED.value());
    }

    @Test
    void shouldNotUpdateCompany_NameAlreadyExists() {
        CompanySignedOutputDTO companySignedOutputDTO = CompanyMapper.INSTANCE.toCompanySignedOutputDTO(companyList.getFirst());
        CompanyUpdateDTO companyUpdateDTO = new CompanyUpdateDTO(companySignedOutputDTO.id(), companySignedOutputDTO.version(), companyList.getLast().getName(), "nowaNazwa@emai.com");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", companySignedOutputDTO.obtainEtag())
                .body(companyUpdateDTO)
                .put(BASE_URI + "/" + companySignedOutputDTO.id())
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        Optional<Company> companyOptional = moopTestService.findCompanyByName(companySignedOutputDTO.name());
        assertTrue(companyOptional.isPresent());
        Company company = companyOptional.get();
        assertEquals(companySignedOutputDTO.name(), company.getName());
        assertEquals(companySignedOutputDTO.email(), company.getEmail());
    }

    @Test
    void shouldNotUpdateCompany_VersionDoesNotMatch() {
        CompanySignedOutputDTO companySignedOutputDTO = CompanyMapper.INSTANCE.toCompanySignedOutputDTO(companyList.getFirst());
        CompanyUpdateDTO companyUpdateDTO = new CompanyUpdateDTO(companySignedOutputDTO.id(), companySignedOutputDTO.version() - 1, "wasder", "nowaNazwa@emai.com");


        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .header("If-Match", companyUpdateDTO.obtainEtag())
                .body(companyUpdateDTO)
                .put(BASE_URI + "/" + companyList.getFirst().getId())
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

    }
}
