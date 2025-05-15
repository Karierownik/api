package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class InvalidLoginOrPasswordException extends UnauthorizedException {
    public InvalidLoginOrPasswordException() {
        super(I18n.INVALID_LOGIN_OR_PASSWORD);
    }
}
