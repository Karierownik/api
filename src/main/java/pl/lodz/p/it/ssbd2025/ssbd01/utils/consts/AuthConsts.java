package pl.lodz.p.it.ssbd2025.ssbd01.utils.consts;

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

}
