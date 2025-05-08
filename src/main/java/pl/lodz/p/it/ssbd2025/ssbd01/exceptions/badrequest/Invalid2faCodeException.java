package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class Invalid2faCodeException extends BadRequestException {
    public Invalid2faCodeException() {
        super(I18n.INVALID_2FA_CODE);
    }
}
