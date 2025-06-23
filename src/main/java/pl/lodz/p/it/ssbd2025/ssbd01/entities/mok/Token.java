package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

import java.time.LocalDateTime;

@Entity
@Table(name = DatabaseConsts.TOKEN_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.TOKEN_ACCOUNT_ID_INDEX, columnList = DatabaseConsts.ACCOUNT_ID),
                @Index(name = DatabaseIndexConsts.TOKEN_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.TOKEN_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Token extends AbstractEntity {

    //zawartość zależna od tokenu, np:
    // jesli CHANGE_EMAIL to będzie to email na który ma być zmieniony,
    // jesli 2fa to hash kodu
    // jesli PASSWORD_RESET to content nie jest potrzebny
    // (już nie jedyny) przypadek kiedy content nie potrzebny to ACTIVATE_ACCOUNT
    @Size(max = ValidationConsts.TOKEN_CONTENT_MAX_LENGTH,
            message = ValidationConsts.TOKEN_CONTENT_TOO_LONG)
    @Column(name = DatabaseConsts.TOKEN_CONTENT, length = ValidationConsts.TOKEN_CONTENT_MAX_LENGTH)
    private String content;

    @NotNull(message = ValidationConsts.TOKEN_TOKEN_TYPE_NULL)
    @Enumerated(EnumType.STRING)
    @Column(name = DatabaseConsts.TOKEN_TYPE, nullable = false, length = ValidationConsts.TOKEN_TOKEN_TYPE_MAX_LENGTH)
    private TokenType tokenType;

    @NotNull(message = ValidationConsts.TOKEN_ACCOUNT_NULL)
    @ManyToOne
    @JoinColumn(name = DatabaseConsts.ACCOUNT_ID, nullable = false,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.TOKEN_ACCOUNT_ID_FK),
            updatable = false)
    private Account account;

    @NotNull(message = ValidationConsts.TOKEN_EXPIRES_AT_NULL)
    @Column(name = DatabaseConsts.TOKEN_EXPIRES_AT, nullable = false)
    private LocalDateTime expiresAt;

    public Token(TokenType tokenType, Account account, LocalDateTime expiresAt) {
        this.tokenType = tokenType;
        this.account = account;
        this.expiresAt = expiresAt;
    }
}
