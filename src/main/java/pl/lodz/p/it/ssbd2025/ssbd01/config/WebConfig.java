package pl.lodz.p.it.ssbd2025.ssbd01.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// default config for now
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${frontend.server.url}")
    private String frontendDomain;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        /* enables CORS requests from any origin to any endpoint in the application */
        registry.addMapping("/**")
                .allowedOrigins(frontendDomain)
                .allowCredentials(true)
                .allowedMethods("*")
                .allowedHeaders("*")
                .exposedHeaders(HttpHeaders.ETAG);
    }
    
}