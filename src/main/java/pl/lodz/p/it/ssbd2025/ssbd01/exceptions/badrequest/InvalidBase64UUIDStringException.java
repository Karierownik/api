package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class InvalidBase64UUIDStringException extends BadRequestException {
    public InvalidBase64UUIDStringException() {
        super(I18n.INVALID_BASE64UUID_STRING_EXCEPTION);
    }
}
