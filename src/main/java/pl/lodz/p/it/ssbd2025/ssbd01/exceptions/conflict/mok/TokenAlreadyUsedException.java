package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class TokenAlreadyUsedException extends ConflictException {
    public TokenAlreadyUsedException() {
        super(I18n.TOKEN_ALREADY_USED_EXCEPTION);
    }
}
