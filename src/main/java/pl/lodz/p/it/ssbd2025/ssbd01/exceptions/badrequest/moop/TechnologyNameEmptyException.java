package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BadRequestException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class TechnologyNameEmptyException extends BadRequestException {
    public TechnologyNameEmptyException() {
        super(I18n.TECHNOLOGY_NAME_EMPTY_EXCEPTION);
    }
}
