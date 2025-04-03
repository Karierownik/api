package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class ProfileAlreadyExistsException extends ConflictException {
    public ProfileAlreadyExistsException() {
        super(I18n.PROFILE_ALREADY_EXIST_EXCEPTION);
    }
}
