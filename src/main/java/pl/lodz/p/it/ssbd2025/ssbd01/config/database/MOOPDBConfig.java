package pl.lodz.p.it.ssbd2025.ssbd01.config.database;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateProperties;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateSettings;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Map;
import java.util.Objects;

@Configuration
@EnableJpaRepositories(
        basePackages = "pl.lodz.p.it.ssbd2025.ssbd01.moop.dao",
        entityManagerFactoryRef = "moopEntityManagerFactory",
        transactionManagerRef = "moopTransactionManager" //realizacja w sposób transakcyjny
)
public class MOOPDBConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.moop")
    public DataSourceProperties moopDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "moopDataSource")
    public DataSource moopDataSource() {
        return moopDataSourceProperties()
                .initializeDataSourceBuilder()
                .build();
    }

    @Bean(name="moopEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean moopEntityManagerFactory(
            @Qualifier("moopDataSource") DataSource dataSource,
            EntityManagerFactoryBuilder builder,
            HibernateProperties hibernateProperties,
            JpaProperties jpaProperties) {

        Map<String, Object> vendorProperties = hibernateProperties.determineHibernateProperties(
                jpaProperties.getProperties(), new HibernateSettings());

        return builder
                .dataSource(dataSource)
                .packages("pl.lodz.p.it.ssbd2025.ssbd01.entities") // todo: bez moop ponieważ wszystkie korzystają z abstract entity, które zawiera Account z mok
                .persistenceUnit("moopPersistenceUnit")
                .properties(vendorProperties)
                .build();
    }

    @Bean(name="moopTransactionManager")
    public PlatformTransactionManager moopTransactionManager(
            @Qualifier("moopEntityManagerFactory") LocalContainerEntityManagerFactoryBean entityManagerFactory) {
        return new JpaTransactionManager(Objects.requireNonNull(entityManagerFactory.getObject()));
    }
}
