package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @Column(name = DatabaseConsts.SPECIALISATION_NAME, unique = true, nullable = false, length = ValidationConsts.SPECIALISATION_NAME_MAX_LENGTH)
    @NotBlank(message = ValidationConsts.SPECIALISATION_NAME_BLANK)
    @Size(min = ValidationConsts.SPECIALISATION_NAME_MIN_LENGTH, message = ValidationConsts.SPECIALISATION_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.SPECIALISATION_NAME_MAX_LENGTH, message = ValidationConsts.SPECIALISATION_NAME_TOO_LONG)
    @Pattern(regexp = "^[A-Za-z\\- ]+$", message = ValidationConsts.SPECIALISATION_NAME_INVALID_FORMAT)
    private String name;

    @Column(name = DatabaseConsts.SPECIALISATION_DESCRIPTION, nullable = false, length = ValidationConsts.SPECIALISATION_DESCRIPTION_MAX_LENGTH)
    @NotBlank(message = ValidationConsts.SPECIALISATION_DESCRIPTION_BLANK)
    @Size(min = ValidationConsts.SPECIALISATION_DESCRIPTION_MIN_LENGTH, message = ValidationConsts.SPECIALISATION_DESCRIPTION_TOO_SHORT)
    @Size(max = ValidationConsts.SPECIALISATION_DESCRIPTION_MAX_LENGTH, message = ValidationConsts.SPECIALISATION_DESCRIPTION_TOO_LONG)
    private String description;

    @ManyToOne
    @JoinColumn(name = DatabaseConsts.SPECIALISATION_DOMAIN_DOMAIN_ID, nullable = false,
                referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.SPECIALISATION_DOMAIN_DOMAIN_ID_FK))
    @NotNull(message = ValidationConsts.SPECIALISATION_DOMAIN_ID_NULL)
    private Domain domain;

    @OneToMany(mappedBy = "specialisation", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    private List<JobOffer> jobOffers;

    public Specialisation(String name, String description, Domain domain) {
        this.name = name;
        this.description = description;
        this.domain = domain;
    }
}
