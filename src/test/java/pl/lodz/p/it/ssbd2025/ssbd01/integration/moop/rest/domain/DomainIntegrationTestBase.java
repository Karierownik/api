package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.domain;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Domain;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class DomainIntegrationTestBase extends IntegrationTestBase {

    protected List<Domain> domainList = new ArrayList<>();

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI += "/domains";
        createInitialDomains();
    }

    void createInitialDomains() {
        List<Domain> domains = List.of(
                new Domain("DomainOne", "Description for Domain1"),
                new Domain("DomainTwo", "Description for Domain2"),
                new Domain("DomainThree", "Description for Domain3")
        );
        domainList = moopTestService.saveAllDomains(domains);
    }
}
