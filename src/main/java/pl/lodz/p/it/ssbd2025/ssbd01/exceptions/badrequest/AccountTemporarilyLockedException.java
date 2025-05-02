package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class AccountTemporarilyLockedException extends BadRequestException {
    public AccountTemporarilyLockedException() {
        super(I18n.ACCOUNT_TEMPORARILY_LOCKED_EXCEPTION);
    }
}
