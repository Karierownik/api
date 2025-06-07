package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer;

import java.util.Objects;

public record JobOfferSystemCreateDTO(
        String title,
        String location,
        String company,
        String description,
        String contractType,
        String department,
        String type,
        String categoryLabel,
        String categoryTag,
        String redirectUrl
) {
    @Override
    public int hashCode() {
        return Objects.hash(title, location, company, description, contractType, department, type, redirectUrl);
    }
}
