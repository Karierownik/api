package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class LastRoleRemovalException extends ConflictException {
    public LastRoleRemovalException() {
        super(I18n.LAST_ROLE_REMOVAL_EXCEPTION);
    }
}
