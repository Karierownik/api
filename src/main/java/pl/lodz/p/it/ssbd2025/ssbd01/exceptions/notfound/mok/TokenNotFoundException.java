package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.NotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class TokenNotFoundException extends NotFoundException {
    public TokenNotFoundException() {
        super(I18n.TOKEN_NOT_FOUND_EXCEPTION);
    }
}
