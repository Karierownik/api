package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.ProfileLocationOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.ProfileTechnologyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.ProfileUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;

import java.util.stream.Collectors;

public class ProfileMapper {
    private ProfileMapper() {
    }

    public static ProfileOutputDTO toProfileOutputDTO(Profile profile) {
        return new ProfileOutputDTO(
                profile.getId(),
                profile.getVersion(),
                profile.getTechnologies().stream()
                        .map(technology -> new ProfileTechnologyOutputDTO(technology.getId(), technology.getName()))
                        .collect(Collectors.toList()),
                profile.getPreferredWorkMode(),
                profile.getEmploymentType(),
                profile.getPreferredLocations().stream()
                        .map(location -> new ProfileLocationOutputDTO(location.getId(), location.getName()))
                        .collect(Collectors.toList()),
                profile.getApplicationLimit());
    }

    public static Profile toProfile(ProfileUpdateDTO profileUpdateDTO) {
        return new Profile(
                null,
                profileUpdateDTO.getTechnologies() != null ?
                        profileUpdateDTO.getTechnologies().stream()
                                .map(technologyName -> new Technology(technologyName, null, 0))
                                .collect(Collectors.toSet()) : null,
                profileUpdateDTO.getPreferredWorkMode() != null ?
                        WorkMode.valueOf(profileUpdateDTO.getPreferredWorkMode()) : null,
                profileUpdateDTO.getEmploymentType() != null ?
                        EmploymentType.valueOf(profileUpdateDTO.getEmploymentType()) : null,
                profileUpdateDTO.getLocations() != null ?
                        profileUpdateDTO.getLocations().stream()
                                .map(Location::new)
                                .collect(Collectors.toSet()) : null,
                0
        );
    }
}
