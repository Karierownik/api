package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

@Entity
@Table(name = DatabaseConsts.EMPLOYMENT_TYPE_TABLE)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmploymentType extends AbstractEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = DatabaseConsts.EMPLOYMENT_TYPE_NAME, unique = true, nullable = false)
    private EmploymentTypeName employmentTypeName;

}
