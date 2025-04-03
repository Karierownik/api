package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

@Entity
@Table(name = DatabaseConsts.TOKEN_TYPE_TABLE)
@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter
public class TokenType extends AbstractEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = DatabaseConsts.TOKEN_TYPE_TABLE, length = 25)
    private TokenTypeEnum tokenTypeEnum;

}
