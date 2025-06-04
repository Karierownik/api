package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.technology;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class TechnologyIntegrationTestBase extends IntegrationTestBase {
    protected List<Technology> technologyList = new ArrayList<>();

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI = "/api/technologies";
        createInitialTechnologies();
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

}

