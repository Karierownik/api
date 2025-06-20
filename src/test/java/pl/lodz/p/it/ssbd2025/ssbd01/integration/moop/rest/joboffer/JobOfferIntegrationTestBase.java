package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.joboffer;

import org.assertj.core.util.Sets;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class JobOfferIntegrationTestBase extends IntegrationTestBase {

    protected List<Domain> domainList = new ArrayList<>();
    protected List<Technology> technologyList = new ArrayList<>();
    protected List<Specialisation> specialisationList = new ArrayList<>();
    protected List<JobOffer> jobOfferList = new ArrayList<>();
    protected List<Company> companyList = new ArrayList<>();
    protected List<Location> locationList = new ArrayList<>();

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI = "/api/job-offers";
        createInitialCompanies();
        createInitialLocations();
        createInitialTechnologies();
        createInitialDomains();
        createInitialSpecialisations();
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

    void createInitialLocations() {
        List<Location> locations = List.of(
                new Location("Krakow"),
                new Location("Warszawa"),
                new Location("Wroclaw")
        );
        locationList = moopTestService.saveAllLocations(locations);
    }

    void createInitialTechnologies() {
        List<Technology> technologies = List.of(
                new Technology("Nie podoba", "Mi sie no, szczególnie że nie spełniają wymogów Walidacji", 1, null),
                new Technology("W jaki sposob", "inicjalizujemy", 0, null),
                new Technology("Dane", "data processing engine", 0, null),
                new Technology("MongoDB", "NoSql Document Database", 0, null)
        );
        technologyList = moopTestService.saveAllTechnologies(technologies);
    }

    void createInitialDomains() {
        List<Domain> domains = List.of(
                new Domain("I have no idea who domain is", "description")
        );
        domainList = moopTestService.saveAllDomains(domains);
    }

    void createInitialSpecialisations() {
        List<Specialisation> specialisations = List.of(
                new Specialisation("Backend", "Best specialisation", domainList.getFirst()),
                new Specialisation("Frontend", "Best specialisation", domainList.getFirst()),
                new Specialisation("Ias", "Best specialisation", domainList.getFirst())
        );
        specialisationList = moopTestService.saveAllSpecialisations(specialisations);
    }

    void createInitialJobOffers() {
        List<JobOffer> jobOffers = List.of(
                new JobOffer("published", "Content ".repeat(100), null, new Location("Krakow"), WorkMode.NO_PREFERENCE, "https://cloudappz.io/careers/9991", EmploymentType.NO_PREFERENCE, "expertiseArea", JobOfferState.PUBLISHED, specialisationList.getFirst(), companyList.getFirst(), Sets.newHashSet(Collections.singletonList(technologyList.getFirst())), false, null),
                new JobOffer("archived", "Content ".repeat(100), null, new Location("Krakow"), WorkMode.NO_PREFERENCE, "https://cloudappz.io/careers/9992", EmploymentType.NO_PREFERENCE, "expertiseArea", JobOfferState.ARCHIVED, specialisationList.get(1), companyList.get(1), technologyList.stream().collect(Collectors.toSet()),  false, null),
                new JobOffer("pending", "Content ".repeat(100), null, new Location("Krakow"), WorkMode.NO_PREFERENCE, "https://cloudappz.io/careers/9993", EmploymentType.NO_PREFERENCE, "expertiseArea", JobOfferState.PENDING, specialisationList.getLast(), companyList.getLast(), Set.of((technologyList.getLast())),  false, null)
        );

        jobOfferList = moopTestService.saveAllJobOffersWithHashes(jobOffers);
    }
}
