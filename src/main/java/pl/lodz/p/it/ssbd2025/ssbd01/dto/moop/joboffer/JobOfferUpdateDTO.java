package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;
import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record JobOfferUpdateDTO(
        @Etaggable UUID id,
        @Etaggable Long version,

        @Size(min = ValidationConsts.JOB_OFFER_TITLE_MIN_LENGTH, message = ValidationConsts.JOB_OFFER_TITLE_TOO_SHORT)
        @Size(max = ValidationConsts.JOB_OFFER_TITLE_MAX_LENGTH, message = ValidationConsts.JOB_OFFER_TITLE_TOO_LONG)
        String title,

        @Sensitive
        @Size(min = ValidationConsts.JOB_OFFER_CONTENT_MIN_LENGTH, message = ValidationConsts.JOB_OFFER_CONTENT_TOO_SHORT)
        @Size(max = ValidationConsts.JOB_OFFER_CONTENT_MAX_LENGTH, message = ValidationConsts.JOB_OFFER_CONTENT_TOO_LONG)
        String content,

        UUID companyId,
        UUID locationId,

        WorkMode workMode,
        EmploymentType employmentType,

        String originUrl,

        @Size(max = ValidationConsts.JOB_OFFER_EXPERTISE_AREA_MAX_LENGTH, message = ValidationConsts.JOB_OFFER_EXPERTISE_AREA_TOO_LONG)
        String expertiseArea,

        UUID specialisationId,

        Set<UUID> technologyIds,

        @Future(message = ValidationConsts.JOB_OFFER_EXPIRATION_DATE_PAST)
        LocalDate expirationDate
) implements EtagSignature, SensitiveToString {
    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }

    @AssertTrue(message = ValidationConsts.JOB_OFFER_TECHNOLOGIES_EMPTY)
    private boolean isTechnologyIds() {
        return technologyIds == null || !technologyIds.isEmpty();
    }
}
