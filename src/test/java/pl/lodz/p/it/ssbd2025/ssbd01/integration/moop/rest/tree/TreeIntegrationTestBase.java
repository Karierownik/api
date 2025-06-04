package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.tree;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class TreeIntegrationTestBase extends IntegrationTestBase {
    protected List<Technology> technologyList = new ArrayList<>();
    protected List<Domain> domainList = new ArrayList<>();
    protected List<Specialisation> specialisationList = new ArrayList<>();
    protected List<JobOffer> jobOfferList = new ArrayList<>();

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI = "/api/tree";
        createInitialDomains();
        createInitialSpecialisations();
        createInitialTechnologies();
        createInitialJobOffers();
    }

    void createInitialDomains() {
        List<Domain> domains = List.of(
                new Domain("DomainOne", "Description for Domain1"),
                new Domain("DomainTwo", "Description for Domain2"),
                new Domain("DomainThree", "Description for Domain3")
        );
        domainList = moopTestService.saveAllDomains(domains);
    }

    void createInitialSpecialisations() {
        List<Specialisation> specialisations = List.of(
                new Specialisation("SpecialisationOne", "Description for Specialisation1", domainList.get(0)),
                new Specialisation("SpecialisationTwo", "Description for Specialisation2", domainList.get(1)),
                new Specialisation("SpecialisationThree", "Description for Specialisation3", domainList.get(2))
        );
        specialisationList = moopTestService.saveAllSpecialisations(specialisations);
    }

    void createInitialTechnologies() {
        List<Technology> technologies = List.of(
                new Technology("Nie podoba", "Mi sie", 0, null),
                new Technology("W jaki sposob", "inicjalizujemy", 1, null),
                new Technology("Dane", "data processing engine", 3, null),
                new Technology("MongoDB", "NoSql Document Database", 0, null)
        );
        technologyList = moopTestService.saveAllTechnologies(technologies);
    }

    void createInitialJobOffers() {
        List<JobOffer> jobOffers = List.of(
                new JobOffer("title", "companyName", "content", new Location("Krakow"), WorkMode.NO_PREFERENCE, "originUrl", EmploymentType.NO_PREFERENCE, "expertiseArea", "company@gmail.com", JobOfferState.PENDING, specialisationList.getFirst(), technologyList.stream().collect(Collectors.toSet())),
                new JobOffer("title", "companyName", "content", new Location("Krakow"), WorkMode.NO_PREFERENCE, "originUrl", EmploymentType.NO_PREFERENCE, "expertiseArea", "company@gmail.com", JobOfferState.PUBLISHED, specialisationList.get(1), technologyList.stream().collect(Collectors.toSet())),
                new JobOffer("title", "companyName", "content", new Location("Krakow"), WorkMode.NO_PREFERENCE, "originUrl", EmploymentType.NO_PREFERENCE, "expertiseArea", "company@gmail.com", JobOfferState.ARCHIVED, specialisationList.get(1), technologyList.stream().collect(Collectors.toSet()))
        );

        jobOfferList = moopTestService.saveAllJobOffers(jobOffers);
    }

}
