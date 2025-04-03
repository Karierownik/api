package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

import java.time.LocalDateTime;

@Entity
@Table(name = DatabaseConsts.TOKEN_TABLE)
@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter
public class Token extends AbstractEntity {

    //zawartość zależna od tokenu, np:
    // jesli CHANGE_EMAIL to będzie to email na który ma być zmieniony,
    // jesli 2fa to hash kodu
    // jesli PASSWORD_RESET to nowe hasło
    // jedyny przypadek kiedy content nie potrzebny to ACTIVATE_ACCOUNT
    @Column(name = DatabaseConsts.TOKEN_CONTENT, nullable = false, length = 128)
    private String content;

    @ManyToOne
    @JoinColumn(name = DatabaseConsts.TOKEN_TYPE_ID, nullable = false,
                referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.TOKEN_TYPE_ID_FK))
    private TokenType tokenTypeEnum;

    @ManyToOne
    @JoinColumn(name = DatabaseConsts.ACCOUNT_ID, nullable = false,
                referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.TOKEN_ACCOUNT_ID_FK))
    private Account account;

    @Column(name = DatabaseConsts.TOKEN_EXPIRES_AT, nullable = false)
    private LocalDateTime expiresAt;


}
