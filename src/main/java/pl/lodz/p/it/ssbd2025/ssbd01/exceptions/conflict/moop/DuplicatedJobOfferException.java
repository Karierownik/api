package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class DuplicatedJobOfferException extends ConflictException {
    public DuplicatedJobOfferException() {
        super(I18n.DUPLICATED_JOB_OFFER_EXCEPTION);
    }
}
