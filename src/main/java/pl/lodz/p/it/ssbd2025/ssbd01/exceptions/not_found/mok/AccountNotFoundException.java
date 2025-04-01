package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.NotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class AccountNotFoundException extends NotFoundException {
    public AccountNotFoundException() {
        super(I18n.ACCOUNT_NOT_FOUND_EXCEPTION);
    }
}
