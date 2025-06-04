package pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;

public class ImageDeleteException extends RuntimeException {
    public ImageDeleteException() {
        super(I18n.IMAGE_DELETE_EXCEPTION);
    }
}
