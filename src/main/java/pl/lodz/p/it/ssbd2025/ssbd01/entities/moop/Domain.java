package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.util.List;

@Table(name = DatabaseConsts.DOMAIN_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.DOMAIN_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.DOMAIN_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@Getter @Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Domain extends AbstractEntity {

    @Column(name = DatabaseConsts.DOMAIN_NAME, unique = true, nullable = false, length = ValidationConsts.DOMAIN_NAME_MAX_LENGTH)
    private String name;

    @Column(name = DatabaseConsts.DOMAIN_DESCRIPTION, nullable = false, length = ValidationConsts.DOMAIN_DESCRIPTION_MAX_LENGTH)
    private String description;

    @OneToMany(mappedBy = "domain", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    private List<Specialisation> specialisations;

    public Domain(String name, String description) {
        super();
        this.name = name;
        this.description = description;
    }
}
