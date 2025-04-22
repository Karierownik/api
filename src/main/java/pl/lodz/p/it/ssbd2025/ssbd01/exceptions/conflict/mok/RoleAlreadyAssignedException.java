package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.ConflictException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class RoleAlreadyAssignedException extends ConflictException {
    public RoleAlreadyAssignedException() {
        super(I18n.ROLE_ALREADY_ASSIGNED_EXCEPTION);
    }
}
