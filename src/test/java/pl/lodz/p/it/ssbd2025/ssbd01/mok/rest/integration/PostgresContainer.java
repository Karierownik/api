package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

public class PostgresContainer {

    private static final String POSTGRESQL_IMAGE = "postgres:17-alpine";
    private static final String ADMIN_NAME = "admin";
    private static final String ADMIN_PASSWORD = "admin";

    @SuppressWarnings("resource")
    private static final PostgreSQLContainer<?> POSTGRESQL_CONTAINER =
        new PostgreSQLContainer<>(DockerImageName.parse(POSTGRESQL_IMAGE))
            .withUsername(ADMIN_NAME)
            .withPassword(ADMIN_PASSWORD)
            .withDatabaseName("ssbd01")
            .withCopyToContainer(MountableFile.forClasspathResource("init_db.sql"),
                    "/docker-entrypoint-initdb.d/create-user.sql");

    static {
        POSTGRESQL_CONTAINER.start();
    }

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.moop.url", POSTGRESQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.mok.url", POSTGRESQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.admin.url", POSTGRESQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.admin.username", ()->ADMIN_NAME);
        registry.add("spring.datasource.admin.password", ()->ADMIN_PASSWORD);
    }
}
