package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.ApplicationException;

public class ConflictException extends ApplicationException {
    public ConflictException(String message) {
        super(message);
    }
}
