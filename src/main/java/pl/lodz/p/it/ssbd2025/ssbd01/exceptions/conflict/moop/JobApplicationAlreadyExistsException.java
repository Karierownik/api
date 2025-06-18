package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class JobApplicationAlreadyExistsException extends ConflictException {
    public JobApplicationAlreadyExistsException() {
        super(I18n.JOB_APPLICATION_ALREADY_EXISTS_EXCEPTION);
    }
}
