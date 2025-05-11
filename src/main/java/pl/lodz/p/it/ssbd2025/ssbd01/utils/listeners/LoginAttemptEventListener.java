package pl.lodz.p.it.ssbd2025.ssbd01.utils.listeners;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AuthenticationService;

@Component
@Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "mokTransactionManager")
@RequiredArgsConstructor
public class LoginAttemptEventListener {
    private final AuthenticationService authenticationService;

    @Value("${login.attempt.limit}")
    private int loginAttemptLimit;

    @Value("${login.attempt.block.hours}")
    private int loginAttemptBlockHours;

    private String getClientIP() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return "unknown";

        HttpServletRequest request = attrs.getRequest();
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0];
        }
        return ip;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        UserDetails principal = (UserDetails) event.getAuthentication().getPrincipal();
        String username = principal.getUsername();
        authenticationService.saveSuccessfulLoginAttempt(username, loginAttemptLimit, getClientIP());
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        if (!(event.getException() instanceof BadCredentialsException)) {
            return;
        }
        String username = (String) event.getAuthentication().getPrincipal();
        authenticationService.saveFailedLoginAttempt(username, loginAttemptLimit, loginAttemptBlockHours, getClientIP());
    }
}
