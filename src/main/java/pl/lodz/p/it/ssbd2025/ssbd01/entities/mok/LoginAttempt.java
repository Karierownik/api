package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.I18n;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.time.LocalDateTime;

@Getter @Setter
@Table(name = DatabaseConsts.LOGIN_ATTEMPT_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.LOGIN_ATTEMPT_ACCOUNT_ID_INDEX, columnList = DatabaseConsts.ACCOUNT_ID),
                @Index(name = DatabaseIndexConsts.LOGIN_ATTEMPT_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.LOGIN_ATTEMPT_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class LoginAttempt extends AbstractEntity {

    @NotNull(message = I18n.LOGIN_ATTEMPT_ACCOUNT_NULL)
    @ManyToOne
    @JoinColumn(name = DatabaseConsts.ACCOUNT_ID,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.LOGIN_ATTEMPT_ACCOUNT_ID_FK),
            nullable = false,
            updatable = false
    )
    private Account account;

    @NotNull(message = I18n.LOGIN_ATTEMPT_DATE_NULL)
    @Column(name = DatabaseConsts.LOGIN_ATTEMPT_TIME, nullable = false)
    private LocalDateTime time = LocalDateTime.now();

    @NotEmpty(message = I18n.LOGIN_ATTEMPT_IP_ADDRESS_EMPTY)
    @Size(min = ValidationConsts.LOGIN_ATTEMPT_IP_ADDRESS_MIN_LENGTH, message = I18n.LOGIN_ATTEMPT_IP_ADDRESS_TOO_SHORT)
    @Size(max = ValidationConsts.LOGIN_ATTEMPT_IP_ADDRESS_MAX_LENGTH,
            message = I18n.LOGIN_ATTEMPT_IP_ADDRESS_TOO_LONG)
    @Column(name = DatabaseConsts.LOGIN_ATTEMPT_IP_ADDRESS, nullable = false, length = ValidationConsts.LOGIN_ATTEMPT_IP_ADDRESS_MAX_LENGTH)
    private String ipAddress;

    @Column(name = DatabaseConsts.LOGIN_ATTEMPT_SUCCESS, nullable = false)
    private boolean success;
}
