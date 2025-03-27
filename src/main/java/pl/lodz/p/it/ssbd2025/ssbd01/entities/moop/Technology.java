package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

import java.util.Set;

@Getter
@Setter
@Table(name = DatabaseConsts.TECHNOLOGY_TABLE)
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Technology extends AbstractEntity {

    @NotNull
    @Column(name = DatabaseConsts.TECHNOLOGY_NAME, unique = true, nullable = false)
    private String name;

    @Column(name = DatabaseConsts.TECHNOLOGY_DESCRIPTION, unique = true, nullable = false)
    private String description;

    @ManyToMany(mappedBy = "technologies")
    private Set<JobOffer> jobOffers;

}
