package pl.lodz.p.it.ssbd2025.ssbd01.utils.consts;

public class ApplicationConsts {

    private ApplicationConsts() {
        throw new IllegalStateException("Utility class");
    }

    public static final String APPLICATION_CONTEXT = "/api";

    public static final int APPLICATION_LIMIT = 10;

    public static final long PASSWORD_RESET_TOKEN_EXPIRATION_MINUTES = 20;
    public static final long EMAIL_VERIFICATION_TOKEN_EXPIRATION_MINUTES = 24;
}
