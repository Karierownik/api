package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class TokenWrongTypeException extends BadRequestException {
    public TokenWrongTypeException() {
        super(I18n.TOKEN_WRONG_TYPE_EXCEPTION);
    }
}
