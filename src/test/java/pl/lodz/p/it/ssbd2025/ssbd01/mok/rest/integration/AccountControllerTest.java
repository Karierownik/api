package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ResponseBodyExtractionOptions;
import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.test.context.TestPropertySource;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateAnyDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.mail.host=localhost",
        "spring.mail.port=3025",
        "spring.mail.protocol=smtp",
        "spring.mail.username=",  // clear auth
        "spring.mail.password="
})
class AccountControllerTest extends PostgresContainer {

    private static final String BASE_URI = "/api/accounts";
    private final String testLogin = "testLogin";
    private final String testPassword = "testPassword123!";
    private final String testEmail = "test@email.com";
    private final String testFirstName = "testFirstName";
    private final String testLastName = "testLastName";

    @LocalServerPort
    private int port;
    @Autowired
    MOKAccountRepository mokAccountRepository;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AuthProvider authProvider;



    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP);


    @BeforeEach
    void setup() {
        RestAssured.port = port;
        mokAccountRepository.deleteAll();
        Account admin = new Account("admin", "P@ssw0rd!", "admin@gmail.com", "Admin", "Admin", "PL");
        accountService.create(admin, Set.of(RoleName.ADMIN));
    }

    @Test
    void shouldFindAllUsersTest() {
        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);
        ResponseBodyExtractionOptions body = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        Assertions.assertFalse(body.as(List.class).isEmpty());
    }

    @Test
    void shouldFindSelfTest(){
        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        AccountOutputDTO response = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .get(BASE_URI+"/self")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .as(AccountOutputDTO.class);

        Assertions.assertEquals(currentUser.getLogin(), response.getLogin());
        Assertions.assertEquals(currentUser.getLastName(), response.getLastName());
        Assertions.assertEquals(currentUser.isActive(), response.isActive());
        Assertions.assertEquals(currentUser.isVerified(), response.isVerified());

    }

    @Test
    void shouldCreateCandidateAccountTest() {


        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO();
        accountCreateCandidateDTO.setLogin(testLogin);
        accountCreateCandidateDTO.setPassword(testPassword);
        accountCreateCandidateDTO.setEmail(testEmail);
        accountCreateCandidateDTO.setFirstName(testFirstName);
        accountCreateCandidateDTO.setLastName(testLastName);

        String createdUserUrl = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(String.valueOf(authCookie))
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        Assertions.assertNotNull(createdUserUrl);

        ResponseBodyExtractionOptions body = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .get(createdUserUrl)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        Assertions.assertEquals(accountCreateCandidateDTO.getLogin(), body.jsonPath().getString("login"));
    }

    @Test
    void shouldCreateAnyAccountTest() {
        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        AccountCreateAnyDTO accountCreateAnyDTO = new AccountCreateAnyDTO();
        accountCreateAnyDTO.setLogin(testLogin);
        accountCreateAnyDTO.setPassword(testPassword);
        accountCreateAnyDTO.setEmail(testEmail);
        accountCreateAnyDTO.setFirstName(testFirstName);
        accountCreateAnyDTO.setLastName(testLastName);

        Set<RoleName> roles = new HashSet<>();
        roles.add(RoleName.MODERATOR);
        roles.add(RoleName.CANDIDATE);
        accountCreateAnyDTO.setRoleNames(roles);

        String createdUserUrl = RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(String.valueOf(authCookie))
                .body(accountCreateAnyDTO)
                .post(BASE_URI)
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        Assertions.assertNotNull(createdUserUrl);

        ResponseBodyExtractionOptions body = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .get(createdUserUrl)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        Assertions.assertEquals(accountCreateAnyDTO.getLogin(), body.jsonPath().getString("login"));
    }
    @Test
    void shouldBlockAccountTest() throws MessagingException {
        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .put(BASE_URI + "/"+currentUser.getLogin()+"/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Assertions.assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        Assertions.assertTrue(messages.length > 0);
        Address[] recipients = messages[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(currentUser.getEmail(), recipientEmail);
        Account blockedUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        Assertions.assertFalse(blockedUser.isActive());
    }

    @Test
    void shouldUnblockAccountTest() throws MessagingException {
        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .delete(BASE_URI + "/"+currentUser.getLogin()+"/block")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        Assertions.assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        Assertions.assertTrue(messages.length > 0);
        Address[] recipients = messages[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(currentUser.getEmail(), recipientEmail);
        Account unblockedUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        Assertions.assertTrue(unblockedUser.isActive());
    }

    @Test
    void updateAccountTest() {
        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO();
        accountCreateCandidateDTO.setLogin(testLogin);
        accountCreateCandidateDTO.setPassword(testPassword);
        accountCreateCandidateDTO.setEmail(testEmail);
        accountCreateCandidateDTO.setFirstName(testFirstName);
        accountCreateCandidateDTO.setLastName(testLastName);

        String createdUserUrl = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .body(accountCreateCandidateDTO)
                .post(BASE_URI + "/register")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .header("location");

        Assertions.assertNotNull(createdUserUrl);

        ResponseBodyExtractionOptions body = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .get(createdUserUrl)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        Assertions.assertEquals(accountCreateCandidateDTO.getLogin(), body.jsonPath().getString("login"));

        AccountUpdateInfoDTO updateInfoDTO = new AccountUpdateInfoDTO();
        updateInfoDTO.setId(UUID.fromString(body.jsonPath().getString("id")));
        updateInfoDTO.setLastName("updatedLastName");

        ResponseBodyExtractionOptions updatedUserBody = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .body(updateInfoDTO)
                .patch(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract();

        Assertions.assertNotNull(updatedUserBody);
        Assertions.assertEquals(updateInfoDTO.getLastName(), updatedUserBody.jsonPath().getString("lastName"));
    }

    @Test
    void shouldAddNewRoleToAccountTest() throws MessagingException {
        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount.setActive(true);
        testAccount.setVerified(true);
        testAccount = accountService.create(testAccount, Set.of(RoleName.CANDIDATE));

        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .post(BASE_URI + "/" + testAccount.getId() + "/add-role")
                .then()
                .statusCode(HttpStatus.OK.value());

        Assertions.assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        Assertions.assertTrue(messages.length > 0);
        Address[] recipients = messages[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(testAccount.getEmail(), recipientEmail);

        ResponseBodyExtractionOptions body = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .get(BASE_URI + "/" + testAccount.getId())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        List<String> roles = body.jsonPath().getList("roles");
        Assertions.assertTrue(roles.contains("MODERATOR"));
    }

    @Test
    void shouldNotAddExistingRoleToAccountTest() {
        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount.setActive(true);
        testAccount.setVerified(true);
        testAccount = accountService.create(testAccount, Set.of(RoleName.CANDIDATE));

        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "CANDIDATE")
                .post(BASE_URI + "/" + testAccount.getId() + "/add-role")
                .then()
                .statusCode(HttpStatus.CONFLICT.value());

        ResponseBodyExtractionOptions body = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .get(BASE_URI + "/" + testAccount.getId())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        List<String> roles = body.jsonPath().getList("roles");
        Assertions.assertTrue(roles.contains("CANDIDATE"));
    }

    @Test
    void shouldRemoveRoleFromAccountTest() throws MessagingException {
        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount.setActive(true);
        testAccount.setVerified(true);
        testAccount = accountService.create(testAccount, Set.of(RoleName.CANDIDATE, RoleName.MODERATOR));

        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .delete(BASE_URI + "/" + testAccount.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.OK.value());

        Assertions.assertTrue(greenMail.waitForIncomingEmail(5000, 1));
        MimeMessage[] messages = greenMail.getReceivedMessages();
        Assertions.assertTrue(messages.length > 0);
        Address[] recipients = messages[0].getRecipients(Message.RecipientType.TO);
        String recipientEmail = ((InternetAddress) recipients[0]).getAddress();
        Assertions.assertEquals(testAccount.getEmail(), recipientEmail);

        ResponseBodyExtractionOptions body = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .get(BASE_URI + "/" + testAccount.getId())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        List<String> roles = body.jsonPath().getList("roles");
        Assertions.assertFalse(roles.contains("MODERATOR"));
        Assertions.assertTrue(roles.contains("CANDIDATE"));
    }

    @Test
    void shouldNotRemoveNonExistingRoleFromAccountTest() {
        Account testAccount = new Account(testLogin, testPassword, testEmail, testFirstName, testLastName, "EN");
        testAccount.setActive(true);
        testAccount.setVerified(true);
        testAccount = accountService.create(testAccount, Set.of(RoleName.CANDIDATE));

        Account currentUser = accountService.findByLogin("admin").orElseThrow(AccountNotFoundException::new);
        ResponseCookie authCookie = authProvider.createAuthCookie(currentUser);

        RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .header("Accept-Language", "en")
                .queryParam("roleName", "MODERATOR")
                .delete(BASE_URI + "/" + testAccount.getId() + "/remove-role")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());

        ResponseBodyExtractionOptions body = RestAssured.given()
                .cookie(String.valueOf(authCookie))
                .contentType(ContentType.JSON)
                .get(BASE_URI + "/" + testAccount.getId())
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body();

        Assertions.assertNotNull(body);
        List<String> roles = body.jsonPath().getList("roles");
        Assertions.assertTrue(roles.contains("CANDIDATE"));
    }

}