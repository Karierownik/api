package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class AccountTemporarilyLockedException extends UnauthorizedException {
    public AccountTemporarilyLockedException() {
        super(I18n.ACCOUNT_TEMPORARILY_LOCKED_EXCEPTION);
    }
}
