package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.profile;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class ProfileIntegrationTestBase extends IntegrationTestBase {
    protected List<Technology> technologyList = new ArrayList<>();
    protected List<Location> locationList = new ArrayList<>();

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI = "/api/profiles";
        createInitialLocations();
        createInitialTechnologies();
    }

    void createInitialTechnologies() {
        List<Technology> technologies = List.of(
                new Technology("Nie podoba", "Mi sie no, szczególnie że nie spełniają wymogów Walidacji", 0, null),
                new Technology("W jaki sposob", "inicjalizujemy", 1, null),
                new Technology("Dane", "data processing engine", 3, null),
                new Technology("MongoDB", "NoSql Document Database", 0, null)
        );
        technologyList = moopTestService.saveAllTechnologies(technologies);
    }

    void createInitialLocations() {
        List<Location> locations = List.of(
                new Location("Krakow"),
                new Location("Era"),
                new Location("Stawiszyn")
        );
        locationList = moopTestService.saveAllLocations(locations);
    }
}
