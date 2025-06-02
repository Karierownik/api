package pl.lodz.p.it.ssbd2025.ssbd01.integration.mok.rest.account;

import org.junit.jupiter.api.BeforeEach;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.integration.IntegrationTestBase;


abstract class AccountIntegrationTestBase extends IntegrationTestBase {
    protected static final String TEST_LOGIN = "testLogin";
    protected static final String TEST_PASSWORD = "testPassword123!";
    protected static final String TEST_EMAIL = "test@email.com";
    protected static final String TEST_FIRST_NAME = "testFirstName";
    protected static final String TEST_LAST_NAME = "testLastName";
    protected static final String TEST_LOCATION = "testLocation";
    protected final AccountCreateCandidateDTO accountCreateCandidateDTO = new AccountCreateCandidateDTO(TEST_LOGIN, TEST_PASSWORD, TEST_EMAIL, TEST_FIRST_NAME, TEST_LAST_NAME, TEST_LOCATION);

    @Override
    @BeforeEach
    public void setup() {
        super.setup();
        BASE_URI = "/api/accounts";
    }
}
