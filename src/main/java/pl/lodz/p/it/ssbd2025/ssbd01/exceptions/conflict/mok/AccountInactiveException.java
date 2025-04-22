package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class AccountInactiveException extends ConflictException {
    public AccountInactiveException() {
        super(I18n.ACCOUNT_INACTIVE_EXCEPTION);
    }
}
