package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile;
import java.util.List;
import java.util.UUID;

public record ProfileUpdateDTO (
    UUID id,
    Long version,
    List<String> technologies,
    String preferredWorkMode,
    String employmentType,
    List<String> locations
){}
