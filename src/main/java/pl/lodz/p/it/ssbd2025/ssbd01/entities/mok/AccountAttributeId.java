package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@AllArgsConstructor
public class AccountAttributeId {

    @NotNull(message = ValidationConsts.ACCOUNT_ATTRIBUTE_ID_ACCOUNT_ID_NULL)
    private UUID account;

    @NotNull(message = ValidationConsts.ACCOUNT_ATTRIBUTE_ID_ACCOUNT_ID_NULL)
    private UUID attribute;
}