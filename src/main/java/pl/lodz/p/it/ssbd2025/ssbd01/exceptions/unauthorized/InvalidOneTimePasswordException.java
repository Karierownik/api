package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class InvalidOneTimePasswordException extends UnauthorizedException {
    public InvalidOneTimePasswordException() {
        super(I18n.INVALID_ONE_TIME_PASSWORD);
    }
}