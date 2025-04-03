package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.SignedDTO;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ProfileUpdateDTO extends SignedDTO {
    private List<String> technologies;
    private String preferredWorkMode;
    private String employmentType;
    private List<String> locations;
}
