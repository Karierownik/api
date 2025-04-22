package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class AccountNotVerifiedException extends RuntimeException {
    public AccountNotVerifiedException() {
        super(I18n.ACCOUNT_NOT_VERIFIED_EXCEPTION);
    }
}
