package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

public record AccountUpdateSelfInfoDTO( // TAK wiem nazwa jest tragiczna ale jak masz pomysł to poproszę
        @Etaggable Long version,
        String firstName,
        String lastName
) implements EtagSignature {

}
