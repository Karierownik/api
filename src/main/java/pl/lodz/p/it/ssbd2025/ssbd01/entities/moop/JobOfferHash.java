package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

@Entity
@Table(name = DatabaseConsts.HASH_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.JOB_OFFER_HASH_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.JOB_OFFER_HASH_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobOfferHash extends AbstractEntity {

    @Column(name = DatabaseConsts.HASH_CONTENT, nullable = false, unique = true)
    @NotBlank(message = ValidationConsts.JOB_OFFER_HASH_CONTENT_BLANK)
    private String content;
}
