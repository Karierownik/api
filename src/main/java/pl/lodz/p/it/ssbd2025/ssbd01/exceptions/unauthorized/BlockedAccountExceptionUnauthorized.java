package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.unauthorized;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class BlockedAccountExceptionUnauthorized extends UnauthorizedException {
    public BlockedAccountExceptionUnauthorized() {
        super(I18n.ACCOUNT_BLOCKED_EXCEPTION);
    }
}
