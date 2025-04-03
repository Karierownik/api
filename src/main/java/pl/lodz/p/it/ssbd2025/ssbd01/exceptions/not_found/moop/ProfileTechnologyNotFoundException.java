package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.NotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class ProfileTechnologyNotFoundException extends NotFoundException {
    public ProfileTechnologyNotFoundException() {
        super(I18n.PROFILE_TECHNOLOGY_NOT_FOUND_EXCEPTION);
    }
}
