package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;


@Getter
@Setter
@Table(name = DatabaseConsts.SPECIALISATION_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.SPECIALISATION_DOMAIN_DOMAIN_ID_INDEX, columnList = DatabaseConsts.SPECIALISATION_DOMAIN_DOMAIN_ID),
                @Index(name = DatabaseIndexConsts.SPECIALISATION_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.SPECIALISATION_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Specialisation extends AbstractEntity {

    @NotNull
    @Column(name = DatabaseConsts.SPECIALISATION_NAME, unique = true, nullable = false, length = ValidationConsts.SPECIALISATION_NAME_MAX_LENGTH)
    private String name;

    @Column(name = DatabaseConsts.SPECIALISATION_DESCRIPTION, nullable = false, length = ValidationConsts.SPECIALISATION_DESCRIPTION_MAX_LENGTH)
    private String description;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = DatabaseConsts.SPECIALISATION_DOMAIN_DOMAIN_ID, nullable = false,
                referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.SPECIALISATION_DOMAIN_DOMAIN_ID_FK))
    private Domain domain;

}
