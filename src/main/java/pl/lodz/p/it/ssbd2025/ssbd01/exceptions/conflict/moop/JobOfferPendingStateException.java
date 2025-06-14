package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class JobOfferPendingStateException extends ConflictException {
    public JobOfferPendingStateException() {
        super(I18n.JOB_OFFER_PENDING_STATE_EXCEPTION);
    }
}

