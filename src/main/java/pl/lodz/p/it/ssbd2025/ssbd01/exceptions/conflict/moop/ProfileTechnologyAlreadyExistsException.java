package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class ProfileTechnologyAlreadyExistsException extends ConflictException {
    public ProfileTechnologyAlreadyExistsException() {
        super(I18n.PROFILE_TECHNOLOGY_ALREADY_EXISTS_EXCEPTION);
    }
}
