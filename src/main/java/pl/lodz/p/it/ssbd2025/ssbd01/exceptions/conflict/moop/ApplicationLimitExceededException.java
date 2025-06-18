package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class ApplicationLimitExceededException extends ConflictException {
    public ApplicationLimitExceededException() {
        super(I18n.APPLICATION_LIMIT_EXCEEDED_EXCEPTION);
    }
}
