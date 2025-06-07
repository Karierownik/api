package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company;


import java.util.UUID;

public record CompanyOutputDTO(
        UUID id,
        String name,
        String email,
        String imageUrl
) {
}
