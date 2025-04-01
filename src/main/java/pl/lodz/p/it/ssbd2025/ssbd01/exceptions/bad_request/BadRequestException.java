package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.bad_request;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.ApplicationException;

public class BadRequestException extends ApplicationException {
    public BadRequestException(String message) {
        super(message);
    }
}
