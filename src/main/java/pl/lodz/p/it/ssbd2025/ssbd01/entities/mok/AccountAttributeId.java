package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@AllArgsConstructor
public class AccountAttributeId {

    private UUID account;
    private UUID attribute;
}