package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

@Entity
@Table(name = DatabaseConsts.HASH_TABLE)
@Getter @Setter
public class JobOfferHash extends AbstractEntity {

    @Column(name = DatabaseConsts.HASH_CONTENT, nullable = false, unique = true)
    private String content;
}
