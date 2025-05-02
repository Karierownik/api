package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountCreateWithRolesDTO extends AccountCreateBasicDTO {

    @NotEmpty
    @NotNull
    Set<RoleName> roleNames;

    public AccountCreateWithRolesDTO(String login, String password, String email, String firstName, String lastName, Set<RoleName> roles) {
        super(login, password, email, firstName, lastName);
        this.roleNames = roles;
    }
}
