package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Table(name = DatabaseConsts.JOB_OFFER_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.JOB_OFFER_LOCATION_ID_INDEX, columnList = DatabaseConsts.JOB_OFFER_LOCATION_ID),
                @Index(name = DatabaseIndexConsts.JOB_OFFER_SPECIALISATION_SPECIALISATION_ID_INDEX, columnList = DatabaseConsts.JOB_OFFER_SPECIALISATION_SPECIALISATION_ID),
                @Index(name = DatabaseIndexConsts.JOB_OFFER_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.JOB_OFFER_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY),
                @Index(name = DatabaseIndexConsts.JOB_OFFER_JOB_OFFER_HASH_ID_INDEX, columnList = DatabaseConsts.JOB_OFFER_JOB_OFFER_HASH_ID)
        })
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class JobOffer extends AbstractEntity {


    @Column(name = DatabaseConsts.JOB_OFFER_JOB_TITLE, nullable = false, length = ValidationConsts.JOB_OFFER_TITLE_MAX_LENGTH)
    @NotBlank(message = ValidationConsts.JOB_OFFER_TITLE_BLANK)
    @Size(min = ValidationConsts.JOB_OFFER_TITLE_MIN_LENGTH, message = ValidationConsts.JOB_OFFER_TITLE_TOO_SHORT)
    @Size(max = ValidationConsts.JOB_OFFER_TITLE_MAX_LENGTH, message = ValidationConsts.JOB_OFFER_TITLE_TOO_LONG)
    private String title;

    @Column(name = DatabaseConsts.JOB_OFFER_CONTENT, nullable = false)
    @NotBlank(message = ValidationConsts.JOB_OFFER_CONTENT_BLANK)
    @Size(min = ValidationConsts.JOB_OFFER_CONTENT_MIN_LENGTH, message = ValidationConsts.JOB_OFFER_CONTENT_TOO_SHORT)
    @Size(max = ValidationConsts.JOB_OFFER_CONTENT_MAX_LENGTH, message = ValidationConsts.JOB_OFFER_CONTENT_TOO_LONG)
    private String content;

    @Column(name = DatabaseConsts.JOB_OFFER_EXPIRATION_DATE)
    @Future(message = ValidationConsts.JOB_OFFER_EXPIRATION_DATE_PAST)
    private LocalDate expirationDate;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = DatabaseConsts.JOB_OFFER_LOCATION_ID,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.JOB_OFFER_LOCATION_ID_FK)
    )
    @Valid
    private Location location;

    @Column(name = DatabaseConsts.JOB_OFFER_WORK_MODE, length = ValidationConsts.WORK_MODE_NAME_MAX_LENGTH)
    @Enumerated(value = EnumType.STRING)
    @NotNull(message = ValidationConsts.JOB_OFFER_WORK_MODE_NULL)
    private WorkMode workMode; // remote, in person, part-remote, "Hybrid (Remote and In Person)"

    @Column(name = DatabaseConsts.JOB_OFFER_ORIGIN_URL)
    @URL(message = ValidationConsts.JOB_OFFER_ORIGIN_URL_INVALID)
    private String originUrl;

    @Column(name = DatabaseConsts.JOB_OFFER_EMPLOYMENT_TYPE, length = ValidationConsts.EMPLOYMENT_TYPE_NAME_MAX_LENGTH)
    @Enumerated(value = EnumType.STRING)
    @NotNull(message = ValidationConsts.JOB_OFFER_EMPLOYMENT_TYPE_NULL)
    private EmploymentType employmentType; // full-time, part-time

    @Column(name = DatabaseConsts.JOB_OFFER_EXPERTISE_AREA, length = ValidationConsts.JOB_OFFER_EXPERTISE_AREA_MAX_LENGTH)
    @Size(max = ValidationConsts.JOB_OFFER_EXPERTISE_AREA_MAX_LENGTH, message = ValidationConsts.JOB_OFFER_EXPERTISE_AREA_TOO_LONG)
    private String expertiseArea;

    @Column(name = DatabaseConsts.JOB_OFFER_STATE, nullable = false, length = ValidationConsts.JOB_OFFER_STATE_MAX_LENGTH)
    @Enumerated(value = EnumType.STRING)
    @NotNull(message = ValidationConsts.JOB_OFFER_STATE_NULL)
    private JobOfferState state;

    @ManyToOne
    @JoinColumn(name = DatabaseConsts.JOB_OFFER_SPECIALISATION_SPECIALISATION_ID, nullable = false,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.JOB_OFFER_SPECIALISATION_SPECIALISATION_ID_FK))
    @NotNull(message = ValidationConsts.JOB_OFFER_SPECIALISATION_NULL)
    private Specialisation specialisation;

    @ManyToOne
    @JoinColumn(name = DatabaseConsts.JOB_OFFER_COMPANY_ID, nullable = false,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.JOB_OFFER_COMPANY_ID_FK))
    @NotNull(message = ValidationConsts.JOB_OFFER_COMPANY_NULL)
    private Company company;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_TABLE,
            joinColumns = @JoinColumn(
                    name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_JOB_OFFER_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_JOB_OFFER_ID_FK)
            ),
            inverseJoinColumns = @JoinColumn(
                    name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_TECHNOLOGY_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_TECHNOLOGY_ID_FK)
            ),
            indexes = {
                    @Index(name = DatabaseIndexConsts.JOB_OFFER_TECHNOLOGY_JOB_OFFER_ID_INDEX, columnList = DatabaseConsts.JOB_OFFER_TECHNOLOGY_JOB_OFFER_ID),
                    @Index(name = DatabaseIndexConsts.JOB_OFFER_TECHNOLOGY_TECHNOLOGY_ID_INDEX, columnList = DatabaseConsts.JOB_OFFER_TECHNOLOGY_TECHNOLOGY_ID)
            }
    )
    @NotNull(message = ValidationConsts.JOB_OFFER_TECHNOLOGIES_NULL)
    private Set<Technology> technologies = new HashSet<>();

    @Column(name = DatabaseConsts.JOB_OFFER_IS_EXTERNAL_OFFER, nullable = false, columnDefinition = "boolean default false")
    private boolean isExternalOffer = false;

    @OneToOne(cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.JOB_OFFER_JOB_OFFER_HASH_ID,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.JOB_OFFER_JOB_OFFER_HASH_ID_FK),
            nullable = false)
    @NotNull(message = ValidationConsts.JOB_OFFER_JOB_OFFER_HASH_NULL)
    private JobOfferHash jobOfferHash;
}
