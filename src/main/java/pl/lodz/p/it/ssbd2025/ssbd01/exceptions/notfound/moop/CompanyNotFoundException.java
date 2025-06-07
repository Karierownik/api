package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.NotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class CompanyNotFoundException extends NotFoundException {
    public CompanyNotFoundException() {
        super(I18n.COMPANY_NOT_FOUND_EXCEPTION);
    }
}
