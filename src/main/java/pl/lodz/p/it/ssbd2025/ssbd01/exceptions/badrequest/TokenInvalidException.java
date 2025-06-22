package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized.UnauthorizedException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class TokenInvalidException extends UnauthorizedException {
    public TokenInvalidException() {
        super(I18n.TOKEN_INVALID_EXCEPTION);
    }
}
