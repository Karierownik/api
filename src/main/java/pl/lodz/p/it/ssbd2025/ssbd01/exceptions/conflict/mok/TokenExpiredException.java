package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class TokenExpiredException extends ConflictException {
    public TokenExpiredException() {
        super(I18n.TOKEN_EXPIRED_EXCEPTION);
    }
}
