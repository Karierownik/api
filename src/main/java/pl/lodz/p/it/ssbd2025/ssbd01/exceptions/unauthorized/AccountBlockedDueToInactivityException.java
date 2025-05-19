package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class AccountBlockedDueToInactivityException extends UnauthorizedException {
    public AccountBlockedDueToInactivityException() {
        super(I18n.ACCOUNT_BLOCKED_DUE_TO_INACTIVITY_CHECK_EMAIL_TO_ACTIVATE);
    }
}
