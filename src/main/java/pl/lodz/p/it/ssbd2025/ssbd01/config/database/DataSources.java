package pl.lodz.p.it.ssbd2025.ssbd01.config.database;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DataSources {


    @Bean
    @ConfigurationProperties("spring.datasource.admin")
    public DataSourceProperties dataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "adminDataSource")
    public DataSource adminDataSource() {
        return dataSourceProperties()
                .initializeDataSourceBuilder()
                .build();
    }


    @Bean
    @ConfigurationProperties("spring.datasource.mok")
    public DataSourceProperties mokDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "mokDataSource")
    public DataSource mokDataSource() {
        return mokDataSourceProperties()
                .initializeDataSourceBuilder()
                .build();
    }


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
}
