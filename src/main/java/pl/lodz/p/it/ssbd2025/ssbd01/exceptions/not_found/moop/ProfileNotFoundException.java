package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.NotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class ProfileNotFoundException extends NotFoundException {
    public ProfileNotFoundException() {
        super(I18n.PROFILE_NOT_FOUND_EXCEPTION);
    }
}
