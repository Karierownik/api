package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

public record AccountChangeSelfPasswordDTO(
        String oldPassword,
        String newPassword
) {
}
