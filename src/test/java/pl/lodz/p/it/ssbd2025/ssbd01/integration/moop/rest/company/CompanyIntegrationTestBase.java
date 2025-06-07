package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.company;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class CompanyIntegrationTestBase extends IntegrationTestBase {

    protected List<Company> companyList = new ArrayList<>();

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI += "/companies";
        createInitialCompanies();
    }

    void createInitialCompanies() {
        List<Company> companies = List.of(
                new Company("Godhead Heavy Industries", null, "handler@godhead.eu"),
                new Company("Karl & Heinrich", null, "handler@godhead.eu"),
                new Company("Cruelty Squad", null, "handler@godhead.eu")
        );
        companyList = moopTestService.saveAllCompanies(companies);
    }
}
