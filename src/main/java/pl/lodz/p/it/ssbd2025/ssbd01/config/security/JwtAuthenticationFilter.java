package pl.lodz.p.it.ssbd2025.ssbd01.config.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.util.WebUtils;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BlockedAccountExceptionBadRequest;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.AuthTokenExpiredException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.BlockedAccountExceptionUnauthorized;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.AccountService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.AuthConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.providers.AuthProvider;

import java.io.IOException;
import java.util.Set;

@RequiredArgsConstructor
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final AuthProvider authProvider;

    private final HandlerExceptionResolver handlerExceptionResolver;

    private final AccountService accountService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        Cookie authCookie = WebUtils.getCookie(request, AuthConsts.AUTH_COOKIE_NAME);
        Cookie refreshCookie = WebUtils.getCookie(request, AuthConsts.REFRESH_COOKIE_NAME);
        if (authCookie == null) {
            if (refreshCookie != null && authProvider.validateToken(refreshCookie.getValue())) {
                Account currentUser = null;
                try {
                    currentUser = accountService.findByLogin(authProvider.extractLogin(refreshCookie.getValue()))
                            .orElseThrow(AuthTokenExpiredException::new);
                    if (!currentUser.isActive()) throw new BlockedAccountExceptionUnauthorized();
                } catch (AuthTokenExpiredException | BlockedAccountExceptionBadRequest e) {
                    handlerExceptionResolver.resolveException(request, response, null, e);
                    return;
                }
                authCookie = authProvider.createAuthCookie(currentUser);
                refreshCookie = authProvider.createRefreshCookie(currentUser);
                response.addCookie(authCookie);
                response.addCookie(refreshCookie);
            } else {
                filterChain.doFilter(request, response);
                return;
            }
        }
        String token = authCookie.getValue();
        if (authProvider.validateToken(token)) {
            String userLogin = authProvider.extractLogin(token);
            Set<String> roles = authProvider.extractRoles(token);
            String[] rolesArray = roles.toArray(String[]::new);
            UserDetails userDetails = User.builder()
                    .username(userLogin)
                    .password("")
                    .roles(rolesArray)
                    .build();
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userDetails.getUsername(), null,
                    userDetails.getAuthorities());
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        filterChain.doFilter(request, response);
    }
}