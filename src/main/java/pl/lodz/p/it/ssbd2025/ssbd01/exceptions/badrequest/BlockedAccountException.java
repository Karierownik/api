package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class BlockedAccountException extends BadRequestException {
    public BlockedAccountException() {
        super(I18n.ACCOUNT_BLOCKED_EXCEPTION);
    }
}
