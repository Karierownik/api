package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = DatabaseConsts.PROFILE_TABLE)
public class Profile extends AbstractEntity {

    //todo: Żadna z klas pakietu odpowiadającego modułowi funkcjonalnemu nie może odwoływać się do żadnej
    // z klas innego pakietu odpowiadającego modułowi funkcjonalnemu. Pakiety modułów funkcjonalnych nie mogą od siebie zależeć
    @OneToOne
    @JoinColumn(name = DatabaseConsts.ACCOUNT_ID,
                nullable = false,
                referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_ACCOUNT_ID_FK))
    private Account account;

    @ManyToMany
    @JoinTable(
            name = DatabaseConsts.PROFILE_TECHNOLOGY_TABLE,
            joinColumns = @JoinColumn(
                    name = DatabaseConsts.PROFILE_TECHNOLOGY_TECHNOLOGY_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_TECHNOLOGY_TECHNOLOGY_ID_FK)
            ),
            inverseJoinColumns = @JoinColumn(
                    name = DatabaseConsts.PROFILE_TECHNOLOGY_PROFILE_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_TECHNOLOGY_PROFILE_ID_FK)
            )
    )
    private Set<Technology> technologies;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name = DatabaseConsts.PROFILE_PREFERRED_WORK_MODE_ID,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_PREFERRED_WORK_MODE_ID_FK),
            nullable = false
    )
    private WorkMode preferredWorkMode;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name = DatabaseConsts.PROFILE_EMPLOYMENT_TYPE_ID,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.PROFILE_EMPLOYMENT_TYPE_ID_FK),
            nullable = false
    )
    private EmploymentType employmentType;

    @Column(name = DatabaseConsts.PROFILE_LOCATION_ENABLED)
    private boolean isLocationEnabled; // użytkownik ustala czy w dopasowywaniu ofert ma być brana pod uwagę lokalizacja





}
