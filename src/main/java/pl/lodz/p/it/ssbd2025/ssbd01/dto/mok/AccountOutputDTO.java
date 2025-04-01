package pl.lodz.p.it.ssbd2025.ssbd01.dto.mok;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.UUID;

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

    public AccountOutputDTO(UUID id, Long version, String login, String email, String firstName, String lastName, boolean active, boolean verified, List<String> list, String language) {
        super(id, version);
        this.login = login;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.active = active;
        this.verified = verified;
        this.roles = list;
        this.language = language;
    }
}
