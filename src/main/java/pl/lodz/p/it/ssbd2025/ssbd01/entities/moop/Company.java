package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;

@Getter
@Setter
@Table(name = DatabaseConsts.COMPANY_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.COMPANY_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.COMPANY_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Company extends AbstractEntity {

    @NotBlank(message = ValidationConsts.COMPANY_NAME_BLANK)
    @Size(min = ValidationConsts.COMPANY_NAME_MIN_LENGTH, message = ValidationConsts.COMPANY_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.COMPANY_NAME_MAX_LENGTH, message = ValidationConsts.COMPANY_NAME_TOO_LONG)
    @Column(name = DatabaseConsts.COMPANY_NAME, unique = true, nullable = false, length = ValidationConsts.COMPANY_NAME_MAX_LENGTH)
    private String name;

    @Column(name = DatabaseConsts.COMPANY_IMGURL, nullable = true, length = ValidationConsts.COMPANY_NAME_MAX_LENGTH)
    private String imageUrl;

    @Email
    @Column(name = DatabaseConsts.COMPANY_EMAIL, length = ValidationConsts.EMAIL_MAX_LENGTH)
    private String email;
}
