package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;


@Getter
@Setter
@Table(name = DatabaseConsts.SPECIALISATION_TABLE)
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Specialisation extends AbstractEntity {

    @NotNull
    @Column(name = DatabaseConsts.SPECIALISATION_NAME, unique = true, nullable = false)
    private String name;

    @Column(name = DatabaseConsts.SPECIALISATION_DESCRIPTION, unique = true, nullable = false)
    private String description;

    @ManyToOne
    @JoinColumn(name = DatabaseConsts.SPECIALISATION_DOMAIN_DOMAIN_ID, nullable = false,
                referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.SPECIALISATION_DOMAIN_DOMAIN_ID_FK))
    private Domain domain;




}
