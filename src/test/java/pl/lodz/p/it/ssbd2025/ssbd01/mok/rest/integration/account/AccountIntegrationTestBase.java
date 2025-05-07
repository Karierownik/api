package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.account;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.store.FolderException;
import com.icegreen.greenmail.util.ServerSetup;
import io.restassured.RestAssured;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Role;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.RoleRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.TokenRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.PostgresContainer;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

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
    static GreenMailExtension greenMail = new GreenMailExtension(new ServerSetup(3025, null, ServerSetup.PROTOCOL_SMTP));
    protected final String testLogin = "testLogin";
    protected final String testPassword = "testPassword123!";
    protected final String testEmail = "test@email.com";
    protected final String testFirstName = "testFirstName";
    protected final String testLastName = "testLastName";
    protected Account admin = new Account("admin", "P@ssw0rd!", "admin@gmail.com", "Admin", "Admin", "PL");
    protected Cookie adminAuthCookie;
    @LocalServerPort
    protected int port;
    @Autowired
    protected AuthProvider authProvider;
    @Autowired
    protected AccountService accountService;
    @Autowired
    protected TokenRepository tokenRepository;
    @Autowired
    MOKAccountRepository mokAccountRepository;
    @Autowired
    private RoleRepository roleRepository;

    @MockitoBean
    protected MailService mailService;


    @Transactional(transactionManager = "adminTransactionManager", propagation = Propagation.REQUIRES_NEW)
    @BeforeEach
    void setup() {
        RestAssured.port = port;
        tokenRepository.deleteAll();
        mokAccountRepository.deleteAllInBatch();
        admin.setActive(true);
        admin.setVerified(true);
        admin.setBlockedTill(null);
        admin = mokAccountRepository.saveAndFlush(admin);
        Role role = roleRepository.findByRoleName(RoleName.ADMIN)
                .orElseGet(() -> roleRepository.saveAndFlush(new Role(RoleName.ADMIN)));
        admin.getRoles().add(role);
        admin = mokAccountRepository.saveAndFlush(admin);
        adminAuthCookie = authProvider.createAuthCookie(admin);
    }

    @AfterEach
    void tearDown() throws FolderException {
        greenMail.purgeEmailFromAllMailboxes();
    }


}
