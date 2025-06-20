package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class NoTechnologiesInJobOfferException extends ConflictException {
    public NoTechnologiesInJobOfferException() {
        super(I18n.NO_TECHNOLOGY_IN_JOB_OFFER_EXCEPTION);
    }
}
