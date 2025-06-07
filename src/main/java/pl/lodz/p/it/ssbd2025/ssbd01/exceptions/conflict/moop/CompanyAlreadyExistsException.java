package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class CompanyAlreadyExistsException extends ConflictException {
    public CompanyAlreadyExistsException() {
        super(I18n.COMPANY_ALREADY_EXISTS_EXCEPTION);
    }
}
