package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.SignedDTO;

import java.util.List;

@Getter @Setter
@NoArgsConstructor
public class AccountOutputDTO extends SignedDTO {
    private String login;
    private String email;
    private String firstName;
    private String lastName;
    private boolean active;
    private boolean verified;
    private List<String> roles;
    private String language;
}
