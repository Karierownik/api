package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class SpecialisationAlreadyExistException extends ConflictException {
    public SpecialisationAlreadyExistException() {
        super(I18n.SPECIALISATION_ALREADY_EXISTS_EXCEPTION);
    }
}
