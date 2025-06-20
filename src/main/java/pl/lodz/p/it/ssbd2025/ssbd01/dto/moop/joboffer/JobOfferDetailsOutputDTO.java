package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record JobOfferDetailsOutputDTO(
        @Etaggable UUID id,
        @Etaggable String version,
        String title,
        String companyName,
        @Sensitive
        String content,
        String locationName,
        String workMode,
        String originUrl,
        String employmentType,
        String expertiseArea,
        String companyEmail,
        String state,
        String companyImageUrl,
        String specialisationName,
        LocalDate expirationDate,
        Set<TechnologyOutputDTO> technologies
) implements EtagSignature, SensitiveToString {
    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }
}
