package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class TokenInvalidException extends ConflictException {
    public TokenInvalidException() {
        super(I18n.TOKEN_INVALID_EXCEPTION);
    }
}
