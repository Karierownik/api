package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.preconditionfailed;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.ApplicationException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class PreconditionFailedException extends ApplicationException {
    public PreconditionFailedException() {
        super(I18n.PRECONDITION_FAILED_EXCEPTION);
    }
}
