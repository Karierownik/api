package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

import java.util.Set;

@Getter
@Setter
@Table(name = DatabaseConsts.JOB_OFFER_TABLE)
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class JobOffer extends AbstractEntity {

    @NotNull
    @Column(name = DatabaseConsts.JOB_OFFER_JOB_TITLE, nullable = false)
    private String title;

    @Column(name = DatabaseConsts.JOB_OFFER_COMPANY_NAME)
    private String companyName;

    @NotNull
    @Column(name = DatabaseConsts.JOB_OFFER_DESCRIPTION, nullable = false)
    private String description;

    @Column(name = DatabaseConsts.JOB_OFFER_LOCATION)
    private String location;

    @Column(name = DatabaseConsts.JOB_OFFER_WORK_MODE)
    private String workMode; // remote, in person, part-remote, "Hybrid (Remote and In Person)"

    @Column(name = DatabaseConsts.JOB_OFFER_ORIGIN_URL)
    private String originUrl;

    @Column(name = DatabaseConsts.JOB_OFFER_EMPLOYMENT_TYPE)
    private String employmentType; // full-time, part-time

    @Column(name = DatabaseConsts.JOB_OFFER_EXPERTISE_AREA)
    private String expertiseArea;

    @Email
    @Column(name = DatabaseConsts.JOB_OFFER_COMPANY_EMAIL)
    private String companyEmail;

    @ManyToMany
    @JoinTable(
            name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_TABLE,
            joinColumns = @JoinColumn(
                    name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_TECHNOLOGY_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_TECHNOLOGY_ID_FK)
            ),
            inverseJoinColumns = @JoinColumn(
                    name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_JOB_OFFER_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.JOB_OFFER_TECHNOLOGY_JOB_OFFER_ID_FK)
            )
    )
    private Set<Technology> technologies;
}
