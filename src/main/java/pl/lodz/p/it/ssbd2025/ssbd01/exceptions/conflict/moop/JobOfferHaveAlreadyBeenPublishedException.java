package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class JobOfferHaveAlreadyBeenPublishedException extends ConflictException {
    public JobOfferHaveAlreadyBeenPublishedException() {
        super(I18n.JOB_OFFER_HAVE_ALREADY_BEEN_PUBLISHED_EXCEPTION);
    }
}
