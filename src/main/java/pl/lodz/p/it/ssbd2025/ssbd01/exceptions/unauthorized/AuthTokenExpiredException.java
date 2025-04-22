package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class AuthTokenExpiredException extends UnauthorizedException {
    public AuthTokenExpiredException() {
        super(I18n.AUTH_TOKEN_EXPIRED_EXCEPTION);
    }
}
