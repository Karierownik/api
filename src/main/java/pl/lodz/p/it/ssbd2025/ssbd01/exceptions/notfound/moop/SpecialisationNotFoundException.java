package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.NotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class SpecialisationNotFoundException extends NotFoundException {
    public SpecialisationNotFoundException() {
        super(I18n.SPECIALISATION_NOT_FOUND_EXCEPTION);
    }
}
