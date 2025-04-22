package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class LoginAlreadyExistsException extends ConflictException {
    public LoginAlreadyExistsException() {
        super(I18n.LOGIN_ALREADY_EXISTS_EXCEPTION);
    }
}
