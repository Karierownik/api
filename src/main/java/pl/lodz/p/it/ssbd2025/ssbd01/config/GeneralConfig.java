package pl.lodz.p.it.ssbd2025.ssbd01.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource(value = {"classpath:key.properties", "classpath:scheduled.properties"})
public class GeneralConfig {
}
