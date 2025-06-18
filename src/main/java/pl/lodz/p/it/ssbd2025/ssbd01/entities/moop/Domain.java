package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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

    @NotBlank(message = ValidationConsts.DOMAIN_NAME_BLANK)
    @Pattern(regexp = "^[A-Za-z\\- ]+$", message = ValidationConsts.DOMAIN_NAME_INVALID_FORMAT)
    @Size(min = ValidationConsts.DOMAIN_NAME_MIN_LENGTH, message = ValidationConsts.DOMAIN_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.DOMAIN_NAME_MAX_LENGTH, message = ValidationConsts.DOMAIN_NAME_TOO_LONG)
    @Column(name = DatabaseConsts.DOMAIN_NAME, unique = true, nullable = false, length = ValidationConsts.DOMAIN_NAME_MAX_LENGTH)
    private String name;

    @NotBlank(message = ValidationConsts.DOMAIN_DESCRIPTION_BLANK)
    @Size(max = ValidationConsts.DOMAIN_DESCRIPTION_MAX_LENGTH, message = ValidationConsts.DOMAIN_DESCRIPTION_TOO_LONG)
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
