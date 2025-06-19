package pl.lodz.p.it.ssbd2025.ssbd01.utils.consts;

public class ApplicationConsts {

    private ApplicationConsts() {
        throw new IllegalStateException("Utility class");
    }

    public static final String APPLICATION_CONTEXT = "/api";

    public static final int APPLICATION_LIMIT = 10;

    public static final long PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES = 20;
    public static final long EMAIL_VERIFICATION_TOKEN_EXPIRATION_HOURS = 24;
    public static final long EMAIL_CHANGE_TOKEN_EXPIRATION_MINUTES = 20;
    public static final long REVOKE_EMAIL_CHANGE_TOKEN_EXPIRATION_HOURS = 24;
    public static final int ONE_TIME_PASSWORD_TOKEN_EXPIRATION_MINUTES = 5;

    public static final int TWO_FACTOR_AUTH_TOKEN_EXPIRATION_MINUTES = 5;
    public static final int UNBLOCK_AFTER_INACTIVITY_EXPIRATION_HOURS = 24;

    public static final int JOB_OFFER_EXPIRATION_DAYS = 30;
}
