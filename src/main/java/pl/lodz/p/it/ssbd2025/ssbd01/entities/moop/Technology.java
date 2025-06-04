package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

@Getter
@Setter
@Table(name = DatabaseConsts.TECHNOLOGY_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.TECHNOLOGY_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.TECHNOLOGY_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Technology extends AbstractEntity {

    @NotNull
    @Column(name = DatabaseConsts.TECHNOLOGY_NAME, unique = true, nullable = false, length = ValidationConsts.TECHNOLOGY_NAME_MAX_LENGTH)
    private String name;

    @Column(name = DatabaseConsts.TECHNOLOGY_DESCRIPTION, unique = true, nullable = false, length = ValidationConsts.TECHNOLOGY_DESCRIPTION_MAX_LENGTH)
    private String description;

    @Column(name = DatabaseConsts.TECHNOLOGY_JOB_OFFER_COUNT, nullable = false, columnDefinition = "integer default 0 CHECK (job_offer_count >= 0)")
    private int jobOfferCount = 0;

    @Column(name = DatabaseConsts.TECHNOLOGY_IMAGE_URL, nullable = true, length = ValidationConsts.TECHNOLOGY_IMAGE_URL_MAX_LENGTH)
    private String imageUrl;

}
