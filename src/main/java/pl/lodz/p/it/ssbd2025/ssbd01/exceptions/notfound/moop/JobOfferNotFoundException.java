package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.NotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class JobOfferNotFoundException extends NotFoundException {
    public JobOfferNotFoundException() {
        super(I18n.JOB_OFFER_NOT_FOUND_EXCEPTION);
    }
}
