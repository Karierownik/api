package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

import java.time.LocalDateTime;

@Getter @Setter
@Table(name = DatabaseConsts.LOGIN_ATTEMPT_TABLE)
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class LoginAttempt extends AbstractEntity {

    @ManyToOne
    @JoinColumn(name = DatabaseConsts.ACCOUNT_ID,
                referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.LOGIN_ATTEMPT_ACCOUNT_ID_FK),
                nullable = false
    )
    private Account account;

    @Column(name = DatabaseConsts.LOGIN_ATTEMPT_TIME, nullable = false)
    private LocalDateTime time = LocalDateTime.now();

    @Column(name = DatabaseConsts.LOGIN_ATTEMPT_IP_ADDRESS, nullable = false, length = 15)
    private String ipAddress;

    @Column(name = DatabaseConsts.LOGIN_ATTEMPT_SUCCESS, nullable = false)
    private boolean success;
}
