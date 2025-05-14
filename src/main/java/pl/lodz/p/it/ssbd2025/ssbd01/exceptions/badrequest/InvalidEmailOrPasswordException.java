package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class InvalidEmailOrPasswordException extends BadRequestException {
    public InvalidEmailOrPasswordException() {
        super(I18n.INVALID_LOGIN_OR_PASSWORD);
    }
}
