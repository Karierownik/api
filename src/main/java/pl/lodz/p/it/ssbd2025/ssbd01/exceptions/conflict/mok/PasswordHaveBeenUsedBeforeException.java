package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class PasswordHaveBeenUsedBeforeException extends ConflictException {
    public PasswordHaveBeenUsedBeforeException() {
        super(I18n.PASSWORD_HAVE_BEEN_USED_BEFORE_EXCEPTION);
    }
}
