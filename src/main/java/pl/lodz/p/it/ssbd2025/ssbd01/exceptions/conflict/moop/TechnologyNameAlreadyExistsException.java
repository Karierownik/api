package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class TechnologyNameAlreadyExistsException extends ConflictException {
    public TechnologyNameAlreadyExistsException() {
        super(I18n.TECHNOLOGY_NAME_ALREADY_EXISTS_EXCEPTION);
    }
}
