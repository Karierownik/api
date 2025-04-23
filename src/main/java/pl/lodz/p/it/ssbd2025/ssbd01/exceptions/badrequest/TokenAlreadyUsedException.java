package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class TokenAlreadyUsedException extends BadRequestException {
    public TokenAlreadyUsedException() {
        super(I18n.TOKEN_ALREADY_USED_EXCEPTION);
    }
}
