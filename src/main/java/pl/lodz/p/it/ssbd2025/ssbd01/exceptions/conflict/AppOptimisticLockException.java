package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class AppOptimisticLockException extends ConflictException {
    public AppOptimisticLockException() {
        super(I18n.OPTIMISTIC_LOCK_EXCEPTION);
    }
}
