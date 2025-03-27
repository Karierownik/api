package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

import java.util.Set;

@Getter @Setter
@Table(name = DatabaseConsts.DOMAIN_TABLE)
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Domain extends AbstractEntity {

    @Column(name = DatabaseConsts.DOMAIN_NAME, unique = true, nullable = false)
    private String name;

    @Column(name = DatabaseConsts.DOMAIN_DESCRIPTION, unique = true, nullable = false)
    private String description;

    @OneToMany(mappedBy = DatabaseConsts.DOMAIN_TABLE, cascade = CascadeType.ALL)
    private Set<Specialisation> specialisations;
}
