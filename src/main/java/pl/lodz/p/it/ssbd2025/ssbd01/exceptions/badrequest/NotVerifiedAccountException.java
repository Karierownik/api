package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class NotVerifiedAccountException extends BadRequestException {
    public NotVerifiedAccountException() {
        super(I18n.ACCOUNT_NOT_VERIFIED_EXCEPTION);
    }
}
