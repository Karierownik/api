package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.NotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class AccountRoleNotFoundException extends NotFoundException {
    public AccountRoleNotFoundException() {
        super(I18n.ACCOUNT_ROLE_NOT_FOUND_EXCEPTION);
    }
}
