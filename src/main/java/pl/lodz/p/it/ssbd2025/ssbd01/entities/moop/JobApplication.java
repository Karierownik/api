package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;


@Entity
@Table(name = DatabaseConsts.JOB_APPLICATION_TABLE)
@Getter @Setter
@NoArgsConstructor
public class JobApplication extends AbstractEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.JOB_APPLICATION_ACCOUNT_ID,
                referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.JOB_APPLICATION_ACCOUNT_ID_FK),
                nullable = false
    )
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.JOB_APPLICATION_JOB_OFFER_ID,
                referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.JOB_APPLICATION_JOB_OFFER_ID_FK),
                nullable = false
    )
    private JobOffer jobOffer;

    @Column(name = DatabaseConsts.JOB_APPLICATION_CV_FILE_PATH)
    private String cvFilePath;

    @Column(name = DatabaseConsts.JOB_APPLICATION_EMAIL_TO_SEND_TO, nullable = false)
    private String emailToSendTo;

}
