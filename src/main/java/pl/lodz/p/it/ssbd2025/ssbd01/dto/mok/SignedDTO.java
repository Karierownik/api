package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;
import java.util.UUID;

@Getter
@NoArgsConstructor
public class SignedDTO {
    private UUID id;
    private Long version;

    public SignedDTO(UUID id, Long version) {
        this.id = id;
        this.version = version;
    }

    public Map<String, String> signedFields() {
        return Map.of(
                "id", id.toString(),
                "version", version.toString()
        );
    }
}
