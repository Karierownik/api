package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BadRequestException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class NoFileSelectedException extends BadRequestException {
    public NoFileSelectedException() {
        super(I18n.NO_FILE_SELECTED_EXCEPTION);
    }
}
