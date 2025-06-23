package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.internal;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InternalIntegrationTestBase extends IntegrationTestBase {

    protected List<Domain> domainList = new ArrayList<>();
    protected List<Technology> technologyList = new ArrayList<>();
    protected List<Specialisation> specialisationList = new ArrayList<>();
    protected List<JobOffer> jobOfferList = new ArrayList<>();
    protected List<Company> companyList = new ArrayList<>();
    protected List<Location> locationList = new ArrayList<>();
    protected Cookie systemAuthCookie;

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI = "/internal/job-offers";
        createInitialCompanies();
        createInitialLocations();
        createInitialTechnologies();
        createInitialDomains();
        createInitialSpecialisations();
        createInitialJobOffers();
        systemAuthCookie = moopTestService.createAuthCookie("scrapper", List.of("system"), Instant.now().plusSeconds(30000));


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
                new Technology("W jaki sposob", "inicjalizujemy", 1, null),
                new Technology("Dane", "data processing engine", 1, null),
                new Technology("MongoDB", "NoSql Document Database", 1, null)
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
                new Specialisation("Ias", "Best specialisation", domainList.getFirst())
        );
        specialisationList = moopTestService.saveAllSpecialisations(specialisations);
    }

    void createInitialJobOffers() {
        List<JobOffer> jobOffers = List.of(
                new JobOffer("title1", "Content ".repeat(100), null, new Location("Krakow"), WorkMode.NO_PREFERENCE, "https://cloudappz.io/careers/9991", EmploymentType.NO_PREFERENCE, "expertiseArea", JobOfferState.PENDING, specialisationList.getFirst(), companyList.getFirst(), technologyList.stream().collect(Collectors.toSet()), true, null),
                new JobOffer("title2", "Content ".repeat(100), null, new Location("Krakow"), WorkMode.NO_PREFERENCE, "https://cloudappz.io/careers/9992", EmploymentType.NO_PREFERENCE, "expertiseArea", JobOfferState.PUBLISHED, specialisationList.getFirst(), companyList.getFirst(), technologyList.stream().collect(Collectors.toSet()), true, null),
                new JobOffer("title3", "Content ".repeat(100), null, new Location("Krakow"), WorkMode.NO_PREFERENCE, "https://cloudappz.io/careers/9993", EmploymentType.NO_PREFERENCE, "expertiseArea", JobOfferState.ARCHIVED, specialisationList.getFirst(), companyList.getFirst(), technologyList.stream().collect(Collectors.toSet()), true, null)
        );

        jobOfferList = moopTestService.saveAllJobOffersWithHashes(jobOffers);
    }
}
