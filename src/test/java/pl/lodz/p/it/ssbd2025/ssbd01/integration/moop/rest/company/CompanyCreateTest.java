package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.company;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanyCreateTest extends CompanyIntegrationTestBase {

    @Test
    void shouldCreateCompany() {
        CompanyCreateDTO companyCreateDTO = new CompanyCreateDTO("Advanced Orbital Instruments", "advanced@advanced.pl");

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(companyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value());

        Optional<Company> companyOptional = moopTestService.findCompanyByName(companyCreateDTO.name());
        assertTrue(companyOptional.isPresent());
        Company company = companyOptional.get();
        assertEquals(companyCreateDTO.name(), company.getName());
        assertEquals(companyCreateDTO.email(), company.getEmail());
    }

    @Test
    void shouldNotCreateCompany_CompanyAlreadyExists() {
        CompanyCreateDTO companyCreateDTO = new CompanyCreateDTO(companyList.getFirst().getName(), "advanced@advanced.pl");

        RestAssured.given()
                .contentType("application/json")
                .cookie(moderatorAuthCookie.getName(), moderatorAuthCookie.getValue())
                .body(companyCreateDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CONFLICT.value());
    }

}
