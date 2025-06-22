package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

@Table(name = DatabaseConsts.JOB_APPLICATION_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.JOB_APPLICATION_ACCOUNT_ID_INDEX, columnList = DatabaseConsts.JOB_APPLICATION_PROFILE_ID),
                @Index(name = DatabaseIndexConsts.JOB_APPLICATION_JOB_OFFER_ID_INDEX, columnList = DatabaseConsts.JOB_APPLICATION_JOB_OFFER_ID),
                @Index(name = DatabaseIndexConsts.JOB_APPLICATION_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.JOB_APPLICATION_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        },
uniqueConstraints = @UniqueConstraint(name = DatabaseConsts.JOB_APPLICATION_JOB_OFFER_PROFILE_UNIQUE, columnNames = {DatabaseConsts.JOB_APPLICATION_PROFILE_ID, DatabaseConsts.JOB_APPLICATION_JOB_OFFER_ID}))
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobApplication extends AbstractEntity {

    @NotNull(message = ValidationConsts.JOB_APPLICATION_PROFILE_NOT_NULL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.JOB_APPLICATION_PROFILE_ID,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.JOB_APPLICATION_PROFILE_ID_FK),
            nullable = false,
            updatable = false
    )
    private Profile profile;

    @NotNull(message = ValidationConsts.JOB_APPLICATION_JOB_OFFER_NOT_NULL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.JOB_APPLICATION_JOB_OFFER_ID,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.JOB_APPLICATION_JOB_OFFER_ID_FK),
            nullable = false,
            updatable = false
    )
    private JobOffer jobOffer;

    @NotBlank(message = ValidationConsts.JOB_APPLICATION_CV_FILE_PATH_NOT_BLANK)
    @Column(name = DatabaseConsts.JOB_APPLICATION_CV_FILE_PATH)
    private String cvFilePath;

}
