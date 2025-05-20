package pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggingConfiguration {
    @Bean
    public RequestResponseLogger requestResponseLoggingFilter() {
        return new RequestResponseLogger();
    }
}
