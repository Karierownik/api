package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.technology;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class TechnologyIntegrationTestBase extends IntegrationTestBase {
    protected List<Domain> domainList = new ArrayList<>();
    protected List<Specialisation> specialisationList = new ArrayList<>();
    protected List<Technology> technologyList = new ArrayList<>();
    protected List<Company> companyList = new ArrayList<>();

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI += "/technologies";
        createInitialDomains();
        createInitialSpecialisations();
        createInitialTechnologies();
        createInitialCompanies();
        createInitialJobOffers();
    }

    void createInitialCompanies() {
        List<Company> companies = List.of(
                new Company("Godhead Heavy Industries", null, "handler@godhead.eu"),
                new Company("Karl & Heinrich", null, "handler@godhead.eu"),
                new Company("Cruelty Squad", null, "handler@godhead.eu")
        );
        companyList = moopTestService.saveAllCompanies(companies);
    }

    void createInitialTechnologies() {
        List<Technology> technologies = List.of(
                new Technology("Nie podoba", "Mi sie no, szczególnie że nie spełniają wymogów Walidacji", 0, null),
                new Technology("W jaki sposob", "inicjalizujemy", 1, null),
                new Technology("Dane ", "data processing engine", 3, null),
                new Technology("MongoDB", "NoSql Document Database", 0, null)
        );
        technologyList = moopTestService.saveAllTechnologies(technologies);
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

    void createInitialJobOffers() {
        Set<Technology> technologies = new HashSet<>(List.of(technologyList.getLast()));
        List<JobOffer> jobOffers = List.of(
                new JobOffer("title", "Content ".repeat(100), null, new Location("Krakow"), WorkMode.NO_PREFERENCE, "https://cloudappz.io/careers/9995", EmploymentType.NO_PREFERENCE, "expertiseArea", JobOfferState.ARCHIVED, specialisationList.getFirst(), companyList.getFirst(), technologies, false, null)
        );
        moopTestService.saveAllJobOffersWithHashes(jobOffers);
    }


}

