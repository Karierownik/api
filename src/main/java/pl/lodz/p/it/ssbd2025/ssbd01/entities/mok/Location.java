package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

@Entity
@Table(name = DatabaseConsts.LOCATION_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.LOCATION_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.LOCATION_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Location extends AbstractEntity {

    @NotBlank(message = ValidationConsts.LOCATION_NAME_BLANK)
    @Pattern(regexp = "^$|^(?=.{2,30}$)([A-Za-zĄĆĘŁŃÓŚŹŻąćęłńóśźż]{2,}(?:[\\s-][A-Za-zĄĆĘŁŃÓŚŹŻąćęłńóśźż]{2,})*)$", message = ValidationConsts.ACCOUNT_LOCATION_INVALID_FORMAT)
    @Column(name = DatabaseConsts.LOCATION_NAME, unique = true, nullable = false, length = ValidationConsts.LOCATION_MAX_LENGTH)
    private String name;

}
