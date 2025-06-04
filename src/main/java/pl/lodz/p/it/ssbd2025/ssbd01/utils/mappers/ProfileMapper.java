package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.*;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;


@Mapper
public interface ProfileMapper {

    ProfileMapper INSTANCE = Mappers.getMapper(ProfileMapper.class);


    @Mapping(source = "employmentType", target = "employmentType", qualifiedByName = "stringToEmploymentType")
    @Mapping(source = "preferredWorkMode", target = "preferredWorkMode", qualifiedByName = "stringToWorkMode")
    @Mapping(target = "technologies", ignore = true)
    @Mapping(target = "preferredLocations", ignore = true)
    @Mapping(target = "account", ignore = true)
    Profile toProfile(ProfileCreateDTO profileCreateDTO);

    @Named("stringToEmploymentType")
    default EmploymentType stringToEmploymentType(String employmentType) {
        try {
            return employmentType == null ? null : EmploymentType.valueOf(employmentType.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Named("stringToWorkMode")
    default WorkMode stringToWorkMode(String workMode) {
        try {
            return workMode == null ? null : WorkMode.valueOf(workMode.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    ProfileOutputDTO toProfileOutputDto(Profile profile);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "preferredWorkMode", source = "preferredWorkMode")
    @Mapping(target = "employmentType", source = "employmentType")
    @Mapping(target = "version", source = "version")
    Profile toProfile(ProfileUpdateDTO profileUpdateDTO);
}


