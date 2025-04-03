package pl.lodz.p.it.ssbd2025.ssbd01.dto.moop;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.SignedDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class ProfileOutputDTO extends SignedDTO {

    private List<ProfileTechnologyOutputDTO> technologies;
    private WorkMode preferredWorkMode;
    private EmploymentType employmentType;
    private List<ProfileLocationOutputDTO> preferredLocations;
    private int applicationLimit;

    public ProfileOutputDTO(UUID id, Long version, List<ProfileTechnologyOutputDTO> technologies, WorkMode preferredWorkMode, EmploymentType employmentType, List<ProfileLocationOutputDTO> preferredLocations, int applicationLimit) {
        super(id, version);
        this.technologies = technologies;
        this.preferredWorkMode = preferredWorkMode;
        this.employmentType = employmentType;
        this.preferredLocations = preferredLocations;
        this.applicationLimit = applicationLimit;
    }
}
