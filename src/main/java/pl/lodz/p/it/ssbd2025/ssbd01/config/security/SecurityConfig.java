package pl.lodz.p.it.ssbd2025.ssbd01.config.security;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.DefaultAuthenticationEventPublisher;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.HandlerExceptionResolver;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.UnauthorizedException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);
    private final CustomUserDetailsService customUserDetailsService;

    private final HandlerExceptionResolver handlerExceptionResolver;

    @Value("${frontend.server.url}")
    private String frontendDomain;

    @Bean
    CorsConfiguration corsConfigurationSource() {
        var corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOrigins(List.of(frontendDomain));
        corsConfig.setAllowCredentials(true);
        corsConfig.setAllowedMethods(List.of("GET", "PATCH", "POST", "PUT", "DELETE"));
        corsConfig.addAllowedHeader("*");
        corsConfig.addExposedHeader(HttpHeaders.ETAG);
        return corsConfig;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests( authorizeRequests ->
                        authorizeRequests
                                .requestMatchers("/api/job-offers/unverified").authenticated()
                                .requestMatchers(
                                        "/api/accounts/register",
                                        "/api/accounts/{login}/reset-password",
                                        "/api/accounts/reset-password",
                                        "/api/accounts/verify-email",
                                        "/api/accounts/inactivity-block",
                                        "/api/auth/login",
                                        "/api/auth/two-factor",
                                        "/api/auth/password-change",
                                        "/api/auth/code-login/request",
                                        "/api/auth/code-login/verify",
                                        "/api/actuator-liveness/flip"
                                ).anonymous()
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/accounts/locations",
                                        "/api/job-offers/published/{id}",
                                        "/api/job-offers/published",
                                        "/api/technologies/paginated",
                                        "/api/job-offers/locations/paginated",
                                        "/api/companies/paginated",
                                        "/api/specialisations/paginated",
                                        "/api/domains",
                                        "/api/specialisations",
                                        "/api/companies",
                                        "/api/technologies",
                                        "/api/work-modes",
                                        "/api/employment-types",
                                        "/api/tree"
                                ).permitAll()
                                .requestMatchers(
                                        "/api/accounts/update-email",
                                        "/api/accounts/revoke-email-update",
                                        "/swagger-ui/*",
                                        "/api/v3/api-docs/**",
                                        "/actuator/**")
                                .permitAll()
                                .anyRequest().authenticated())
                .cors(cors -> cors.configurationSource(_ -> corsConfigurationSource()))
                .sessionManagement(sessionManagement ->
                        sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(customizer -> customizer
                        .accessDeniedHandler(customAccessDeniedHandler())
                        .authenticationEntryPoint(customAuthenticationEntryPoint())
                )
        ;
        return http.build();
    }

    private AuthenticationEntryPoint customAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            String clientIp = getClientIp(request);
            String requestUri = (String) request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI);

            // If forward URI is null (not forwarded), use the current request URI
            if (requestUri == null) {
                requestUri = request.getRequestURI();
            }
            String method = request.getMethod();

            log.warn("Unauthorized access attempt - Endpoint: {} {}, IP: {}, Error: {}",
                    method, requestUri, clientIp, authException.getMessage());
            handlerExceptionResolver.resolveException(request, response, null, new UnauthorizedException(I18n.UNAUTHORIZED));
        };
    }

    @Bean
    public AccessDeniedHandler customAccessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String clientIp = getClientIp(request);
            String requestUri = request.getRequestURI();
            String method = request.getMethod();

            // Log who tried to access what
            log.warn("Forbidden access attempt - Endpoint: {} {}, IP: {}, User: {}, Error: {}",
                    method, requestUri, clientIp,
                    authentication != null ? authentication.getName() : "unknown",
                    accessDeniedException.getMessage());
            handlerExceptionResolver.resolveException(request, response, null, accessDeniedException);

        };
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(customUserDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationEventPublisher authenticationEventPublisher
            (ApplicationEventPublisher applicationEventPublisher) {
        return new DefaultAuthenticationEventPublisher(applicationEventPublisher);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

}
