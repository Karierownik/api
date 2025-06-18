package pl.lodz.p.it.ssbd2025.ssbd01.integration;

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
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations.MOKTestServiceImpl;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations.MOOPTestServiceImpl;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.storage.StorageService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class IntegrationTestBase extends PostgresContainer {
    protected String BASE_URI = "/api";
    protected Account admin;
    protected Account candidate;
    protected Account moderator;
    protected Cookie adminAuthCookie;
    protected Cookie candidateAuthCookie;
    protected Cookie moderatorAuthCookie;
    @LocalServerPort
    protected int port;
    @Autowired
    protected AuthProvider authProvider;
    @Autowired
    protected MOKTestServiceImpl testService;
    @Autowired
    protected PasswordEncoder passwordEncoder;
    @Autowired
    protected MOOPTestServiceImpl moopTestService;

    @MockitoBean
    protected MailService mailService;

    @MockitoBean
    protected StorageService storageService;

    @BeforeEach
    public void setup() {
        RestAssured.port = port;
        moopTestService.deleteJobApplicationsInBatch();
        moopTestService.deleteJobOffersInBatch();
        moopTestService.deleteJobOfferHashInBatch();
        moopTestService.deleteProfileInBatch();
        moopTestService.deleteTechnologyInBatch();
        moopTestService.deleteSpecialisationsInBatch();
        moopTestService.deleteDomainsInBatch();
        moopTestService.deleteCompanyInBatch();
        testService.deleteAllInBatch();
        moopTestService.deleteLocationsInBatch();

        admin = testService.createAdmin();
        candidate = testService.createCandidate();
        moderator = testService.createModerator();

        adminAuthCookie = authProvider.createAuthCookie(admin);
        candidateAuthCookie = authProvider.createAuthCookie(candidate);
        moderatorAuthCookie = authProvider.createAuthCookie(moderator);
    }

}
