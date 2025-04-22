package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;


class PostgresContainer {

    private static final String POSTGRESQL_IMAGE = "postgres:17-alpine";
    private static final String ADMIN_NAME = "admin";
    private static final String ADMIN_PASSWORD = "admin";

    private static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse(POSTGRESQL_IMAGE))
            .withUsername(ADMIN_NAME)
            .withPassword(ADMIN_PASSWORD)
            .withDatabaseName("ssbd01")
            .withInitScript("init_db.sql");

    // DynamicPropertySource, by wstrzykiwać właściwości do Springa
    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.moop.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.mok.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.admin.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.admin.username", ()->ADMIN_NAME);
        registry.add("spring.datasource.admin.password", ()->ADMIN_PASSWORD);
        registry.add("spring.datasource.admin.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.admin.name", () -> "adminDS");
    }

//     Tworzymy kontener na potrzeby każdego testu
    @BeforeAll
    static void setUp() {
        postgres.start();
    }

    @AfterAll
    static void tearDown() {
        postgres.stop();
    }
}
