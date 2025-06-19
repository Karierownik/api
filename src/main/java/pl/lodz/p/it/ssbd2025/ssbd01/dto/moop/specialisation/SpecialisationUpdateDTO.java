package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.util.UUID;

public record SpecialisationUpdateDTO(
        @Etaggable
        @NotNull(message = ValidationConsts.SPECIALISATION_ID_NULL)
        UUID id,

        @Sensitive
        @NotBlank(message = ValidationConsts.SPECIALISATION_NAME_BLANK)
        @Size(min = ValidationConsts.SPECIALISATION_NAME_MIN_LENGTH, message = ValidationConsts.SPECIALISATION_NAME_TOO_SHORT)
        @Size(max = ValidationConsts.SPECIALISATION_NAME_MAX_LENGTH, message = ValidationConsts.SPECIALISATION_NAME_TOO_LONG)
        @Pattern(regexp = "^[A-Za-z\\- ]+$", message = ValidationConsts.SPECIALISATION_NAME_INVALID_FORMAT)
        String name,

        @Sensitive
        @NotBlank(message = ValidationConsts.SPECIALISATION_DESCRIPTION_BLANK)
        @Size(min = ValidationConsts.SPECIALISATION_DESCRIPTION_MIN_LENGTH, message = ValidationConsts.SPECIALISATION_DESCRIPTION_TOO_SHORT)
        @Size(max = ValidationConsts.SPECIALISATION_DESCRIPTION_MAX_LENGTH, message = ValidationConsts.SPECIALISATION_DESCRIPTION_TOO_LONG)
        String description,

        @NotNull(message = ValidationConsts.SPECIALISATION_DOMAIN_ID_NULL)
        UUID domainId,
        @Etaggable Long version
) implements SensitiveToString, EtagSignature {

    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}

