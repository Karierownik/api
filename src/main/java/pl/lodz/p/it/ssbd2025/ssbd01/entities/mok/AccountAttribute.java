package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

@Entity
@Table(name = DatabaseConsts.ACCOUNT_ATTRIBUTE_TABLE,
        indexes = {

                @Index(name = DatabaseIndexConsts.ACCOUNT_ATTRIBUTE_ATTRIBUTE_ID_INDEX, columnList = DatabaseConsts.ACCOUNT_ATTRIBUTE_ATTRIBUTE_ID),
                @Index(name = DatabaseIndexConsts.ACCOUNT_ATTRIBUTE_ACCOUNT_ID_INDEX, columnList = DatabaseConsts.ACCOUNT_ATTRIBUTE_ACCOUNT_ID)

        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@IdClass(AccountAttributeId.class)
public class AccountAttribute {

    @Id
    @Valid
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.ACCOUNT_ATTRIBUTE_ACCOUNT_ID, nullable = false,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.ACCOUNT_ATTRIBUTE_ACCOUNT_ID_FK))
    private Account account;

    @Id
    @Valid
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = DatabaseConsts.ACCOUNT_ATTRIBUTE_ATTRIBUTE_ID, nullable = false,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.ACCOUNT_ATTRIBUTE_ATTRIBUTE_ID_FK))
    private Attribute attribute;

    @NotBlank(message = ValidationConsts.ATTRIBUTE_VALUE_BLANK)
    @Column(name = DatabaseConsts.ACCOUNT_ATTRIBUTE_VALUE, length = ValidationConsts.ATTRIBUTE_VALUE_MAX_LENGTH, nullable = false, updatable = true)
    private String value;

}
