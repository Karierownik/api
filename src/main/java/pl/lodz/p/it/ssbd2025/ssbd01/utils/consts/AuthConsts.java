package pl.lodz.p.it.ssbd2025.ssbd01.utils.consts;

import java.time.temporal.ChronoUnit;

public class AuthConsts {
    private AuthConsts() {
        throw new IllegalStateException("Utility class");
    }

    public static final String JWT_ROLES = "roles";
    public static final String JWT_ISSUER = "SSBD01";
    public static final String AUTH_COOKIE_NAME = "ssbd01_auth";
    public static final String REFRESH_COOKIE_NAME = "ssbd01_refresh";
    public static final String TWO_FACTOR_AUTH_COOKIE_NAME = "ssbd01_two_factor";
    public static final String ONE_TIME_PASSWORD_AUTH_COOKIE_NAME = "ssbd01_one_time_password";
    public static final String PASSWORD_CHANGE_COOKIE_NAME = "ssbd01_password_change";

    public static final long AUTH_TOKEN_TTL = 10;
    public static final long REFRESH_TOKEN_TTL = 15;
    public static final long ONE_TIME_CODE_TTL = 5;

    public static final ChronoUnit TOKEN_TTL_UNIT= ChronoUnit.MINUTES;

}
