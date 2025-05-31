package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.integration.profile;

import io.restassured.RestAssured;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.PostgresContainer;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations.MOKTestServiceImpl;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.ProfileService;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations.MOOPTestServiceImpl;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
abstract class ProfileIntegrationTestBase extends PostgresContainer {
    protected static final String BASE_URI = "/api/profiles";
    protected final String testLogin = "testLogin";
    protected final String testPassword = "testPassword123!";
    protected final String testEmail = "test@email.com";
    protected final String testFirstName = "testFirstName";
    protected final String testLastName = "testLastName";
    protected final String testLocation = "testLocation";
    protected Account admin = new Account("admin", "P@ssw0rd!", "admin@gmail.com", "Admin", "Admin", "PL");
    protected Account candidate = new Account("candidate", "P@ssw0rd!", "candidate@gmail.com", "Admin", "Admin", "PL");
    protected Account moderator = new Account("moderator", "P@ssw0rd!", "moderator@gmail.com", "Admin", "Admin", "PL");
    protected List<Technology> technologyList = new ArrayList<>();
    protected List<Location> locationList = new ArrayList<>();
    protected Cookie adminAuthCookie;
    protected Cookie candidateAuthCookie;
    protected Cookie moderatorAuthCookie;
    @LocalServerPort
    protected int port;
    @Autowired
    protected AuthProvider authProvider;
    @Autowired
    protected ProfileService profileService;
    @Autowired
    protected MOKTestServiceImpl testService;
    @Autowired
    protected MOOPTestServiceImpl moopTestService;
    @Autowired
    protected PasswordEncoder passwordEncoder;

    @MockitoBean
    protected MailService mailService;

    @BeforeEach
    void setup() {
        RestAssured.port = port;
        moopTestService.deleteProfileInBatch();
        moopTestService.deleteTechnologyInBatch();
        testService.deleteAllInBatch();
        moopTestService.deleteLocationsInBatch();
        admin.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        moderator.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        candidate.setPasswordHash(passwordEncoder.encode("P@ssw0rd!"));
        admin.setActive(true);
        admin.setVerified(true);
        admin.setBlockedTill(null);
        admin = testService.saveAndFlush(admin);
        Role role = testService.findByRoleName(RoleName.ADMIN);
        admin.getRoles().add(role);
        admin = testService.saveAndFlush(admin);

        candidate.setActive(true);
        candidate.setVerified(true);
        candidate.setBlockedTill(null);
        candidate = testService.saveAndFlush(candidate);
        role = testService.findByRoleName(RoleName.CANDIDATE);
        candidate.getRoles().add(role);
        candidate = testService.saveAndFlush(candidate);

        moderator.setActive(true);
        moderator.setVerified(true);
        moderator.setBlockedTill(null);
        moderator = testService.saveAndFlush(moderator);
        role = testService.findByRoleName(RoleName.MODERATOR);
        moderator.getRoles().add(role);
        moderator = testService.saveAndFlush(moderator);

        adminAuthCookie = authProvider.createAuthCookie(admin);
        candidateAuthCookie = authProvider.createAuthCookie(candidate);
        moderatorAuthCookie = authProvider.createAuthCookie(moderator);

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
