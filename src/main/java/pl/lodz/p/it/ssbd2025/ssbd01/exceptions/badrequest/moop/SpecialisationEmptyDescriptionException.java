package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BadRequestException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class SpecialisationEmptyDescriptionException extends BadRequestException {
    public SpecialisationEmptyDescriptionException() {
        super(I18n.SPECIALISATION_EMPTY_DESCRIPTION_EXCEPTION);
    }
}
