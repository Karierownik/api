package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.ApplicationException;

public class NotFoundException extends ApplicationException {
    public NotFoundException(String message) {
        super(message);
    }
}
