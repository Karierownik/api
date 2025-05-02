package pl.lodz.p.it.ssbd2025.ssbd01.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.retry.annotation.EnableRetry;

@Configuration
@PropertySource(value = {
        "classpath:key.properties",
        "classpath:scheduled.properties",
        "classpath:retry.properties",
        "classpath:login.properties"
})
@EnableRetry
public class GeneralConfig {
}
