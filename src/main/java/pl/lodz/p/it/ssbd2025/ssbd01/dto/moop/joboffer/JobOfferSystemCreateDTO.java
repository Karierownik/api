package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import lombok.SneakyThrows;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.technology.TechnologyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.Sensitive;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.sensitivedatahider.SensitiveToString;

import java.util.List;
import java.util.Objects;

public record JobOfferSystemCreateDTO(
        String title,
        String location,
        String company,
        @Sensitive String description,
        String contractType,
        String department,
        String type,
        String categoryLabel,
        String categoryTag,
        String redirectUrl,
        String originUrl,
        List<TechnologyCreateDTO> technologies
) implements SensitiveToString {
    @SneakyThrows
    @Override
    public String toString() {
        return sensitiveToString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, location, company, description, contractType, department, type, redirectUrl);
    }
}
