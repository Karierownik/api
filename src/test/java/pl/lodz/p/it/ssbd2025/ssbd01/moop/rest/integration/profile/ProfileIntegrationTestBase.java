package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.integration.profile;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.integration.IntegrationTestBase;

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
        technologyList.add(
                moopTestService.saveAndFlush(new Technology("Nie podoba", "Mi sie", 0))
        );
        technologyList.add(
                moopTestService.saveAndFlush(new Technology("W jaki sposob", "inicjalizujemy", 1))
        );
        technologyList.add(
                moopTestService.saveAndFlush(new Technology("Dane", "data processing engine", 3))
        );
        technologyList.add(
                moopTestService.saveAndFlush(new Technology("MongoDB", "NoSql Document Database", 0))
        );
    }

    void createInitialLocations() {
        locationList.add(
                moopTestService.saveAndFlush(new Location("Krakow"))
        );
        locationList.add(
                moopTestService.saveAndFlush(new Location("Era"))
        );
        locationList.add(
                moopTestService.saveAndFlush(new Location("Stawiszyn"))
        );

    }
}
