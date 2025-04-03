package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class ProfileLocationOutputDTO {
    private UUID id;
    private String name;

    public ProfileLocationOutputDTO(UUID id, String name) {
        this.id = id;
        this.name = name;
    }
}
