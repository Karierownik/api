package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.SneakyThrows;
import org.hibernate.validator.constraints.URL;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record JobOfferCreateDTO(
        @NotBlank(message = ValidationConsts.JOB_OFFER_TITLE_BLANK)
        @Size(min = ValidationConsts.JOB_OFFER_TITLE_MIN_LENGTH, message = ValidationConsts.JOB_OFFER_TITLE_TOO_SHORT)
        @Size(max = ValidationConsts.JOB_OFFER_TITLE_MAX_LENGTH, message = ValidationConsts.JOB_OFFER_TITLE_TOO_LONG)
        String title,

        @NotBlank(message = ValidationConsts.JOB_OFFER_CONTENT_BLANK)
        @Size(min = ValidationConsts.JOB_OFFER_CONTENT_MIN_LENGTH, message = ValidationConsts.JOB_OFFER_CONTENT_TOO_SHORT)
        @Size(max = ValidationConsts.JOB_OFFER_CONTENT_MAX_LENGTH, message = ValidationConsts.JOB_OFFER_CONTENT_TOO_LONG)
        @Sensitive
        String content,

        @NotNull(message = ValidationConsts.JOB_OFFER_COMPANY_NULL)
        UUID companyId,
        UUID locationId,

        @NotNull
        WorkMode workMode,
        @NotNull
        EmploymentType employmentType,

        @URL(message = ValidationConsts.JOB_OFFER_ORIGIN_URL_INVALID)
        String originUrl,

        @Size(max = ValidationConsts.JOB_OFFER_EXPERTISE_AREA_MAX_LENGTH, message = ValidationConsts.JOB_OFFER_EXPERTISE_AREA_TOO_LONG)
        String expertiseArea,

        @NotNull(message = ValidationConsts.JOB_OFFER_SPECIALISATION_NULL)
        UUID specialisationId,

        @NotNull(message = ValidationConsts.JOB_OFFER_TECHNOLOGIES_NULL)
        Set<UUID> technologyIds,

        @Future(message = ValidationConsts.JOB_OFFER_EXPIRATION_DATE_PAST)
        LocalDate expirationDate
) implements SensitiveToString {
        @SneakyThrows
        @Override
        public String toString() {
                return sensitiveToString();
        }
}
