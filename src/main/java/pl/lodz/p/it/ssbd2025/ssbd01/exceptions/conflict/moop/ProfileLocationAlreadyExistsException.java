package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class ProfileLocationAlreadyExistsException extends ConflictException {
    public ProfileLocationAlreadyExistsException() {
        super(I18n.PROFILE_LOCATION_ALREADY_EXIST_EXCEPTION);
    }
}
