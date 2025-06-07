package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class JobOffersWithTechnologyExists extends ConflictException {
    public JobOffersWithTechnologyExists() {
        super(I18n.JOB_OFFER_WITH_TECHNOLOGY_EXISTS_EXCEPTION);
    }
}
