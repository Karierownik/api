package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class BadFileTypeException extends BadRequestException {
    public BadFileTypeException() {
        super(I18n.BAD_FILETYPE);
    }
}
