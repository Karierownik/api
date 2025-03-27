package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;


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
@Table(name = DatabaseConsts.WORK_MODE_TABLE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkMode extends AbstractEntity {

    @Column(name = DatabaseConsts.WORK_MODE_NAME, unique = true, nullable = false)
    private WorkModeName name;
}
