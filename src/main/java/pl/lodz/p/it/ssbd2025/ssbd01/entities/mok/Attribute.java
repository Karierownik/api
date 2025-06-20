package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;


@Entity
@Table(name = DatabaseConsts.ATTRIBUTE_TABLE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Attribute extends AbstractEntity {

    @NotBlank(message = ValidationConsts.ATTRIBUTE_NAME_BLANK)
    @Column(name = DatabaseConsts.ATTRIBUTE_NAME, unique = true, nullable = false, length = ValidationConsts.ATTRIBUTE_NAME_MAX_LENGTH, updatable = false)
    private String name;

}