package pl.lodz.p.it.ssbd2025.ssbd01.utils.providers;


import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.SameSiteCookies;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.AuthConsts;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class AuthProvider {

    @Value("${secret.key}")
    private String secret;

    private long authTokenTTL = 10;
    private long refreshTokenTTL = 15;
    private long authTokenOneTimeCodeTTL = 5;

    // when user signs in using email and one-time code - use this method, and set shorter expiration time
    public String createAuthToken(Account account, Instant expiration) {
        return JWT.create()
                .withSubject(account.getLogin())
                .withClaim(AuthConsts.JWT_ROLES, account.getRoles().stream().map(role ->
                        role.getRoleName().toString().toUpperCase()).toList())
                .withIssuedAt(Instant.now())
                .withExpiresAt(expiration)
                .withIssuer(AuthConsts.JWT_ISSUER)
                .sign(Algorithm.HMAC256(secret));
    }

    // account token - token with login only to identify current user
    public String createAccountToken(Account account, Instant expiration) {
        //no roles needed in refresh token
        return JWT.create()
                .withSubject(account.getLogin())
                .withIssuedAt(Instant.now())
                .withExpiresAt(expiration)
                .withIssuer(AuthConsts.JWT_ISSUER)
                .sign(Algorithm.HMAC256(secret));
    }

    public Cookie createAuthCookie(Account account) {
        Instant expiration = Instant.now().plus(authTokenTTL, ChronoUnit.MINUTES);
        String authToken = createAuthToken(account, expiration);
        Cookie authCookie = new Cookie(AuthConsts.AUTH_COOKIE_NAME, authToken);
        authCookie.setHttpOnly(true);
        authCookie.setSecure(true);
        authCookie.setPath("/");
        authCookie.setMaxAge((int) Duration.between(Instant.now(), expiration).toSeconds());
        authCookie.setAttribute("SameSite", SameSiteCookies.STRICT.toString());
        return authCookie;
    }

    public Cookie createRefreshCookie(Account account) {
        Instant expiration = Instant.now().plus(refreshTokenTTL, ChronoUnit.MINUTES);
        String authToken = createAccountToken(account, expiration);
        Cookie refreshCookie = new Cookie(AuthConsts.REFRESH_COOKIE_NAME, authToken);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge((int) Duration.between(Instant.now(), expiration).toSeconds());
        refreshCookie.setAttribute("SameSite", SameSiteCookies.STRICT.toString());
        return refreshCookie;
    }

    public Cookie createTwoFactorAuthCookie(Account account) {
        Instant expiration = Instant.now().plus(ApplicationConsts.TWO_FACTOR_AUTH_TOKEN_EXPIRATION_MINUTES, ChronoUnit.MINUTES);
        String authToken = createAccountToken(account, expiration);
        Cookie twoFactorAuthCookie = new Cookie(AuthConsts.TWO_FACTOR_AUTH_COOKIE_NAME, authToken);
        twoFactorAuthCookie.setHttpOnly(true);
        twoFactorAuthCookie.setSecure(true);
        twoFactorAuthCookie.setPath("/");
        twoFactorAuthCookie.setMaxAge((int) Duration.between(Instant.now(), expiration).toSeconds());
        twoFactorAuthCookie.setAttribute("SameSite", SameSiteCookies.STRICT.toString());
        return twoFactorAuthCookie;
    }

    public Cookie createAuthCookieOneTimeCode(Account account) {
        Instant expiration = Instant.now().plus(authTokenOneTimeCodeTTL, ChronoUnit.MINUTES);
        String authToken = createAuthToken(account, expiration);
        Cookie authCookie = new Cookie(AuthConsts.AUTH_COOKIE_NAME, authToken);
        authCookie.setHttpOnly(true);
        authCookie.setSecure(true);
        authCookie.setPath("/");
        authCookie.setMaxAge((int) Duration.between(Instant.now(), expiration).toSeconds());
        authCookie.setAttribute("SameSite", SameSiteCookies.STRICT.toString());
        return authCookie;
    }

    public String extractLogin(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getSubject();
    }

    public Set<String> extractRoles(String token) {
        DecodedJWT jwt = JWT.decode(token);
        List<String> roles = jwt.getClaim("roles").asList(String.class);
        return new HashSet<>(roles);
    }

    public boolean validateToken(String token) {
        try {
            JWT.require(Algorithm.HMAC256(secret))
                    .build()
                    .verify(token);
        } catch (JWTVerificationException e) {
            return false;
        }
        DecodedJWT decodedJWT = JWT.decode(token);
        return decodedJWT.getExpiresAt().after(Date.from(Instant.now()));
    }

    public Cookie expireCookie(Cookie cookie) {
        cookie.setMaxAge(0);
        return cookie;
    }

    public String getRandomNumber(int length) {
        int[] digitsArray = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(digitsArray.length);
            sb.append(digitsArray[randomIndex]);
        }
        return sb.toString();
    }

    public Cookie createOneTimePasswordAuthCookie(Account account) {
        Instant expiration = Instant.now().plus(ApplicationConsts.ONE_TIME_PASSWORD_TOKEN_EXPIRATION_MINUTES, ChronoUnit.MINUTES);
        String authToken = createAccountToken(account, expiration);
        Cookie oneTimePasswordAuthCookie = new Cookie(AuthConsts.ONE_TIME_PASSWORD_AUTH_COOKIE_NAME, authToken);
        oneTimePasswordAuthCookie.setHttpOnly(true);
        oneTimePasswordAuthCookie.setSecure(true);
        oneTimePasswordAuthCookie.setPath("/");
        oneTimePasswordAuthCookie.setMaxAge((int) Duration.between(Instant.now(), expiration).toSeconds());
        oneTimePasswordAuthCookie.setAttribute("SameSite", SameSiteCookies.STRICT.toString());
        return oneTimePasswordAuthCookie;
    }


    public String generateOneTimePassword(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            sb.append(characters.charAt(index));
        }
        return sb.toString();
    }

    public Cookie createPasswordChangeCookie(Account account) {
        Instant expiration = Instant.now().plus(authTokenTTL, ChronoUnit.MINUTES);
        String authToken = createAccountToken(account, expiration);
        Cookie passwordChangeCookie = new Cookie(AuthConsts.PASSWORD_CHANGE_COOKIE_NAME, authToken);
        passwordChangeCookie.setHttpOnly(true);
        passwordChangeCookie.setSecure(true);
        passwordChangeCookie.setPath("/");
        passwordChangeCookie.setMaxAge((int) Duration.between(Instant.now(), expiration).toSeconds());
        passwordChangeCookie.setAttribute("SameSite", SameSiteCookies.STRICT.toString());
        return passwordChangeCookie;
    }
}
