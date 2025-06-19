package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class JobOfferPublishedStateException extends ConflictException {
    public JobOfferPublishedStateException() {
        super(I18n.JOB_OFFER_PUBLISHED_STATE_EXCEPTION);
    }
}
