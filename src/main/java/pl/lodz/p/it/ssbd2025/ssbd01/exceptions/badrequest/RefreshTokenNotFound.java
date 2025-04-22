package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class RefreshTokenNotFound extends BadRequestException {
    public RefreshTokenNotFound() {
        super(I18n.REFRESH_TOKEN_NOT_FOUND);
    }
}
