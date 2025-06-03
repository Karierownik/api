package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.specialisation;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Domain;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class SpecialisationIntegrationTestBase extends IntegrationTestBase {

    protected List<Domain> domainList = new ArrayList<>();
    protected List<Specialisation> specialisationList = new ArrayList<>();

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI += "/specialisations";
        createInitialDomains();
        createInitialSpecialisations();
    }

    void createInitialSpecialisations() {
        List<Specialisation> specialisations = List.of(
                new Specialisation("SpecialisationOne", "Description for Specialisation1", domainList.get(0)),
                new Specialisation("SpecialisationTwo", "Description for Specialisation2", domainList.get(1)),
                new Specialisation("SpecialisationThree", "Description for Specialisation3", domainList.get(2))
        );
        specialisationList = moopTestService.saveAllSpecialisations(specialisations);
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
