package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import lombok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.util.HashSet;
import java.util.Set;

@Table(name = DatabaseConsts.PROFILE_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.PROFILE_ACCOUNT_ID_INDEX, columnList = DatabaseConsts.PROFILE_ACCOUNT_ID),
                @Index(name = DatabaseIndexConsts.PROFILE_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.PROFILE_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile extends AbstractEntity {

    @OneToOne
    @JoinColumn(name = DatabaseConsts.PROFILE_ACCOUNT_ID,
            nullable = false,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_ACCOUNT_ID_FK),
            updatable = false)
    private Account account;

    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = DatabaseConsts.PROFILE_TECHNOLOGY_TABLE,
            joinColumns = @JoinColumn(
                    name = DatabaseConsts.PROFILE_TECHNOLOGY_PROFILE_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_TECHNOLOGY_PROFILE_ID_FK)
            ),
            inverseJoinColumns = @JoinColumn(
                    name = DatabaseConsts.PROFILE_TECHNOLOGY_TECHNOLOGY_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_TECHNOLOGY_TECHNOLOGY_ID_FK)
            ),
            indexes = {
                    @Index(name = DatabaseIndexConsts.PROFILE_TECHNOLOGY_PROFILE_ID_INDEX, columnList = DatabaseConsts.PROFILE_TECHNOLOGY_PROFILE_ID),
                    @Index(name = DatabaseIndexConsts.PROFILE_TECHNOLOGY_TECHNOLOGY_ID_INDEX, columnList = DatabaseConsts.PROFILE_TECHNOLOGY_TECHNOLOGY_ID)
            }
    )
    private Set<Technology> technologies = new HashSet<>();

    @Column(name = DatabaseConsts.PROFILE_PREFERRED_WORK_MODE, length = ValidationConsts.WORK_MODE_NAME_MAX_LENGTH)
    @Enumerated(value = EnumType.STRING)
    private WorkMode preferredWorkMode;

    @Column(name = DatabaseConsts.PROFILE_EMPLOYMENT_TYPE_NAME, length = ValidationConsts.EMPLOYMENT_TYPE_NAME_MAX_LENGTH)
    @Enumerated(value = EnumType.STRING)
    private EmploymentType employmentType;

    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = DatabaseConsts.PROFILE_LOCATION_TABLE,
            joinColumns = @JoinColumn(
                    name = DatabaseConsts.PROFILE_LOCATION_PROFILE_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_LOCATION_PROFILE_ID_FK)
            ),
            inverseJoinColumns = @JoinColumn(
                    name = DatabaseConsts.PROFILE_LOCATION_LOCATION_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_LOCATION_LOCATION_ID_FK)
            ),
            indexes = {
                    @Index(name = DatabaseIndexConsts.PROFILE_LOCATION_PROFILE_ID_INDEX, columnList = DatabaseConsts.PROFILE_LOCATION_PROFILE_ID),
                    @Index(name = DatabaseIndexConsts.PROFILE_LOCATION_LOCATION_ID_INDEX, columnList = DatabaseConsts.PROFILE_LOCATION_LOCATION_ID)
            }
    )
    private Set<Location> preferredLocations = new HashSet<>();

    @Builder.Default
    @Column(name = DatabaseConsts.PROFILE_APPLICATION_LIMIT, nullable = false, updatable = false, columnDefinition = "integer default " + ApplicationConsts.APPLICATION_LIMIT)
    @Setter(AccessLevel.NONE)
    private int applicationLimit = ApplicationConsts.APPLICATION_LIMIT; // limit aplikacji na oferty pracy
}
