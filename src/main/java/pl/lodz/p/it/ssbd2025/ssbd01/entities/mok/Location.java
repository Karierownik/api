package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

@Entity
@Table(name = DatabaseConsts.LOCATION_TABLE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Location extends AbstractEntity {

    @Column(name = DatabaseConsts.LOCATION_NAME, nullable = false, length = 25)
    private String name;

}
