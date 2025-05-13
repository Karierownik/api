package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class LoginTokenNotFoundException extends BadRequestException {
    public LoginTokenNotFoundException() {
        super(I18n.LOGIN_TOKEN_NOT_FOUND_EXCEPTION);
    }
}
