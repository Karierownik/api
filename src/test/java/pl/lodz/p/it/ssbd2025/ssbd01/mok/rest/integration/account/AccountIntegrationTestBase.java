package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import io.restassured.RestAssured;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.TokenRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.PostgresContainer;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.mail.host=localhost",
        "spring.mail.port=3025",
        "spring.mail.protocol=smtp",
        "spring.mail.username=",  // clear auth
        "spring.mail.password="
})
abstract class AccountIntegrationTestBase extends PostgresContainer {

    protected static final String BASE_URI = "/api/accounts";
    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP);
    protected final String testLogin = "testLogin";
    protected final String testPassword = "testPassword123!";
    protected final String testEmail = "test@email.com";
    protected final String testFirstName = "testFirstName";
    protected final String testLastName = "testLastName";
    protected final Account admin = new Account("admin", "P@ssw0rd!", "admin@gmail.com", "Admin", "Admin", "PL");
    protected Cookie adminAuthCookie;
    @LocalServerPort
    protected int port;
    @Autowired
    protected AccountService accountService;
    @Autowired
    protected AuthProvider authProvider;
    @Autowired
    protected TokenRepository tokenRepository;
    @Autowired
    MOKAccountRepository mokAccountRepository;

    @BeforeEach
    void setup() {
        RestAssured.port = port;
        tokenRepository.deleteAll();
        RestAssured.port = port;
        mokAccountRepository.deleteAll();
        accountService.create(admin, Set.of(RoleName.ADMIN));
        admin.setActive(true);
        admin.setVerified(true);
        admin.setBlockedTill(null);
        mokAccountRepository.save(admin);
        adminAuthCookie = authProvider.createAuthCookie(admin);
    }
}
